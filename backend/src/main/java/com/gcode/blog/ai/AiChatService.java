package com.gcode.blog.ai;

import com.gcode.blog.entity.AiConversation;
import com.gcode.blog.entity.AiMessage;
import com.gcode.blog.entity.User;
import com.gcode.blog.repository.AiConversationRepository;
import com.gcode.blog.repository.AiMessageRepository;
import com.gcode.blog.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * AI 对话业务层：管理会话、历史、prompt 拼装、调 DeepSeek。
 */
@Service
public class AiChatService {

    private final AiConversationRepository conversationRepository;
    private final AiMessageRepository messageRepository;
    private final UserRepository userRepository;
    private final DeepSeekClient deepSeek;
    private final AiProperties props;

    /** 默认 system prompt，避免配置缺失时也能工作 */
    private static final Map<String, String> DEFAULT_PROMPTS = Map.of(
            "CHAT", "你是 G·Code 平台的 AI 助手，帮助开发者解答求职、编程、八股相关问题。回答要简洁、结构化、有重点。",
            "INTERVIEW_MOCK", "你是一位资深技术面试官。请基于用户提供的岗位与级别，逐题提问；用户回答后，你给出评分（1-5）+ 改进建议，再问下一题。",
            "RESUME", "你是简历优化专家。请基于 STAR 法则改写用户提供的简历段落，强调成果数据，避免空泛形容词。",
            "EXPLAIN", "你是一位技术导师，请用清晰的结构（背景 → 原理 → 示例 → 易错点）讲解用户提出的概念或代码。",
            "COMPANY", "你是公司情报分析师，请基于提供的资料从「业务亮点 / 潜在风险 / 适合人群」三个维度做结构化分析。"
    );

    public AiChatService(AiConversationRepository conversationRepository,
                         AiMessageRepository messageRepository,
                         UserRepository userRepository,
                         DeepSeekClient deepSeek,
                         AiProperties props) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.deepSeek = deepSeek;
        this.props = props;
    }

    /** 取或新建会话 */
    public AiConversation getOrCreate(Long conversationId, Long userId, String scene) {
        if (conversationId != null) {
            AiConversation c = conversationRepository.findById(conversationId)
                    .orElseThrow(() -> new IllegalArgumentException("会话不存在"));
            if (!c.getUser().getId().equals(userId)) {
                throw new IllegalArgumentException("无权访问该会话");
            }
            return c;
        }
        AiConversation c = new AiConversation();
        User user = userRepository.findById(userId).orElseThrow();
        c.setUser(user);
        c.setScene(scene == null ? "CHAT" : scene);
        c.setTitle("新对话");
        return conversationRepository.save(c);
    }

    /** 拼装请求 messages：system + 历史 + 新 user 消息 */
    public List<Map<String, String>> buildMessages(AiConversation conv, String userInput) {
        List<Map<String, String>> messages = new ArrayList<>();
        String systemPrompt = props.getPrompts().getOrDefault(conv.getScene(),
                DEFAULT_PROMPTS.getOrDefault(conv.getScene(), DEFAULT_PROMPTS.get("CHAT")));
        messages.add(Map.of("role", "system", "content", systemPrompt));

        // 历史（限制最近 20 条避免上下文爆炸）
        List<AiMessage> history = messageRepository.findByConversationIdOrderByIdAsc(conv.getId());
        int start = Math.max(0, history.size() - 20);
        for (int i = start; i < history.size(); i++) {
            AiMessage m = history.get(i);
            messages.add(Map.of("role", m.getRole(), "content", m.getContent()));
        }

        messages.add(Map.of("role", "user", "content", userInput));
        return messages;
    }

    /** 保存用户消息 */
    public AiMessage saveUserMessage(AiConversation conv, String content) {
        AiMessage m = new AiMessage();
        m.setConversation(conv);
        m.setRole("user");
        m.setContent(content);
        m.setTokens(estimateTokens(content));
        return messageRepository.save(m);
    }

    /** 保存 assistant 回复，更新会话 */
    public AiMessage saveAssistantMessage(AiConversation conv, String content) {
        AiMessage m = new AiMessage();
        m.setConversation(conv);
        m.setRole("assistant");
        m.setContent(content);
        m.setTokens(estimateTokens(content));
        AiMessage saved = messageRepository.save(m);

        // 首次回复后用前 20 字作为标题
        if ("新对话".equals(conv.getTitle())) {
            long count = messageRepository.countByConversationId(conv.getId());
            if (count <= 2) {
                String title = content.replaceAll("\\s+", " ").trim();
                if (title.length() > 20) title = title.substring(0, 20);
                if (!title.isEmpty()) conv.setTitle(title);
            }
        }
        conv.setUpdatedAt(LocalDateTime.now());
        conversationRepository.save(conv);
        return saved;
    }

    public List<Map<String, Object>> listUserConversations(Long userId) {
        return conversationRepository.findByUserIdOrderByUpdatedAtDesc(userId).stream()
                .map(c -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", c.getId());
                    m.put("title", c.getTitle());
                    m.put("scene", c.getScene());
                    m.put("updatedAt", c.getUpdatedAt());
                    return m;
                }).toList();
    }

    public List<Map<String, Object>> listMessages(Long conversationId, Long userId) {
        AiConversation c = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("会话不存在"));
        if (!c.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("无权访问该会话");
        }
        return messageRepository.findByConversationIdOrderByIdAsc(conversationId).stream()
                .map(m -> {
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put("id", m.getId());
                    map.put("role", m.getRole());
                    map.put("content", m.getContent());
                    map.put("createdAt", m.getCreatedAt());
                    return map;
                }).toList();
    }

    public void deleteConversation(Long conversationId, Long userId) {
        AiConversation c = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("会话不存在"));
        if (!c.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("无权删除该会话");
        }
        messageRepository.findByConversationIdOrderByIdAsc(conversationId)
                .forEach(messageRepository::delete);
        conversationRepository.delete(c);
    }

    public DeepSeekClient client() { return deepSeek; }

    private int estimateTokens(String s) {
        if (s == null) return 0;
        // 中文 1 字 ≈ 1 token，英文按 4 字符估算，粗略
        return Math.max(1, s.length());
    }
}
