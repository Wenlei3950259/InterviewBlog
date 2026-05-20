package com.gcode.blog.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * DeepSeek HTTP 客户端。
 * 使用 OpenAI 兼容的 /v1/chat/completions 协议，支持 stream=true 流式输出。
 * 仅依赖 JDK HttpClient + Jackson（Spring Boot 已自带），不引入新依赖。
 */
@Component
public class DeepSeekClient {

    private static final Logger log = LoggerFactory.getLogger(DeepSeekClient.class);

    private final AiProperties props;
    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient http;

    public DeepSeekClient(AiProperties props) {
        this.props = props;
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
    }

    /**
     * 流式调用 DeepSeek。每收到一个 token 就回调 onChunk。
     *
     * @param messages 历史 + 当前消息，[{role, content}, ...]
     * @param onChunk  每收到一个 delta 内容的回调
     * @return 完整拼接后的回复文本
     */
    public String streamChat(List<Map<String, String>> messages, Consumer<String> onChunk) {
        AiProperties.DeepSeek cfg = props.getDeepseek();
        if (cfg.getApiKey() == null || cfg.getApiKey().isBlank()) {
            throw new IllegalStateException("DeepSeek API Key 未配置");
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", cfg.getModel());
        body.put("messages", messages);
        body.put("stream", true);
        body.put("temperature", 0.7);

        String json;
        try {
            json = mapper.writeValueAsString(body);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("请求体序列化失败", e);
        }

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(cfg.getBaseUrl() + "/v1/chat/completions"))
                .timeout(Duration.ofSeconds(cfg.getTimeoutSeconds()))
                .header("Authorization", "Bearer " + cfg.getApiKey())
                .header("Content-Type", "application/json")
                .header("Accept", "text/event-stream")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();

        StringBuilder fullText = new StringBuilder();
        try {
            HttpResponse<java.io.InputStream> resp = http.send(req, HttpResponse.BodyHandlers.ofInputStream());
            if (resp.statusCode() != 200) {
                String err = new String(resp.body().readAllBytes(), StandardCharsets.UTF_8);
                log.warn("DeepSeek non-200 status={} body={}", resp.statusCode(), err);
                throw new RuntimeException("DeepSeek 返回错误：HTTP " + resp.statusCode());
            }
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(resp.body(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (!line.startsWith("data:")) continue;
                    String data = line.substring(5).trim();
                    if (data.isEmpty() || "[DONE]".equals(data)) continue;
                    try {
                        JsonNode root = mapper.readTree(data);
                        JsonNode delta = root.path("choices").path(0).path("delta").path("content");
                        if (!delta.isMissingNode() && !delta.isNull()) {
                            String piece = delta.asText();
                            if (!piece.isEmpty()) {
                                fullText.append(piece);
                                try { onChunk.accept(piece); } catch (Exception ignore) { /* 前端断连 */ }
                            }
                        }
                    } catch (Exception parseEx) {
                        log.debug("Parse SSE line failed: {}", data, parseEx);
                    }
                }
            }
        } catch (Exception e) {
            log.error("DeepSeek 调用失败", e);
            throw new RuntimeException("DeepSeek 调用失败：" + e.getMessage(), e);
        }
        return fullText.toString();
    }
}
