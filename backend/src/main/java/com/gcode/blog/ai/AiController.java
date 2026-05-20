package com.gcode.blog.ai;

import com.gcode.blog.common.R;
import com.gcode.blog.entity.AiConversation;
import com.gcode.blog.security.AuthUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

/**
 * AI 助手接口。
 * - GET    /ai/conversations            会话列表
 * - GET    /ai/conversations/{id}/messages   历史消息
 * - DELETE /ai/conversations/{id}       删除会话
 * - POST   /ai/chat/stream              发送消息（SSE 流式响应）
 *
 * 所有接口都要求登录。
 */
@RestController
@RequestMapping("/ai")
public class AiController {

    private static final Logger log = LoggerFactory.getLogger(AiController.class);

    private final AiChatService service;

    public AiController(AiChatService service) {
        this.service = service;
    }

    @GetMapping("/conversations")
    public R<List<Map<String, Object>>> listConversations(@AuthenticationPrincipal AuthUser me) {
        require(me);
        return R.ok(service.listUserConversations(me.id()));
    }

    @GetMapping("/conversations/{id}/messages")
    public R<List<Map<String, Object>>> messages(@PathVariable Long id, @AuthenticationPrincipal AuthUser me) {
        require(me);
        return R.ok(service.listMessages(id, me.id()));
    }

    @DeleteMapping("/conversations/{id}")
    public R<?> deleteConversation(@PathVariable Long id, @AuthenticationPrincipal AuthUser me) {
        require(me);
        service.deleteConversation(id, me.id());
        return R.ok();
    }

    /**
     * 流式聊天。前端用 EventSource 或 fetch+ReadableStream 消费。
     * 事件格式：
     *   event: meta      data: {"conversationId": 123}
     *   event: delta     data: "增量文本片段"
     *   event: done      data: "ok"
     *   event: error     data: "错误信息"
     */
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatStream(@RequestBody Map<String, Object> body,
                                 @AuthenticationPrincipal AuthUser me) {
        // ⚠️ 同步路径校验：必须在返回 SseEmitter 前完成，否则一旦 Security
        //    后续抛 AccessDeniedException 时 response 已 commit，会触发
        //    "response is already committed" 二次异常。
        if (me == null) {
            throw new IllegalArgumentException("请先登录后再使用 AI 助手");
        }
        String message = body.get("message") == null ? "" : body.get("message").toString().trim();
        if (message.isEmpty()) throw new IllegalArgumentException("消息不能为空");

        Long conversationId = body.get("conversationId") == null ? null
                : Long.valueOf(body.get("conversationId").toString());
        String scene = body.get("scene") == null ? "CHAT" : body.get("scene").toString();

        SseEmitter emitter = new SseEmitter(120_000L); // 2 分钟超时

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                AiConversation conv = service.getOrCreate(conversationId, me.id(), scene);
                emitter.send(SseEmitter.event().name("meta")
                        .data(Map.of("conversationId", conv.getId(), "title", conv.getTitle())));

                service.saveUserMessage(conv, message);
                List<Map<String, String>> messages = service.buildMessages(conv, message);

                String full = service.client().streamChat(messages, piece -> {
                    try {
                        emitter.send(SseEmitter.event().name("delta").data(piece));
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    }
                });

                if (full != null && !full.isEmpty()) {
                    service.saveAssistantMessage(conv, full);
                }
                emitter.send(SseEmitter.event().name("done").data("ok"));
                emitter.complete();
            } catch (Exception e) {
                log.warn("AI stream failed", e);
                try {
                    emitter.send(SseEmitter.event().name("error").data(e.getMessage()));
                    emitter.complete();
                } catch (Exception ignore) {
                    emitter.completeWithError(e);
                }
            }
        });

        return emitter;
    }

    private static void require(AuthUser me) {
        if (me == null) throw new IllegalArgumentException("请先登录");
    }
}
