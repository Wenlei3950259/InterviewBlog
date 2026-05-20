package com.gcode.blog.ai;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * AI 相关配置。读取自 application.yml 的 app.ai 节点。
 * <p>
 * 支持环境变量覆盖（Spring Boot 标准能力）：
 * - DEEPSEEK_API_KEY → app.ai.deepseek.api-key
 */
@org.springframework.context.annotation.Configuration
@ConfigurationProperties(prefix = "app.ai")
public class AiProperties {

    private DeepSeek deepseek = new DeepSeek();

    /** 不同场景的 System Prompt，按场景定向 AI 风格 */
    private Map<String, String> prompts = new LinkedHashMap<>();

    public DeepSeek getDeepseek() { return deepseek; }
    public void setDeepseek(DeepSeek deepseek) { this.deepseek = deepseek; }

    public Map<String, String> getPrompts() { return prompts; }
    public void setPrompts(Map<String, String> prompts) { this.prompts = prompts; }

    public static class DeepSeek {
        /** API Key。必须通过环境变量 DEEPSEEK_API_KEY 或 application-local.yml 注入，禁止硬编码！ */
        private String apiKey;
        private String baseUrl = "https://api.deepseek.com";
        private String model = "deepseek-chat";
        /** 单条响应超时（秒） */
        private int timeoutSeconds = 60;

        public String getApiKey() { return apiKey; }
        public void setApiKey(String apiKey) { this.apiKey = apiKey; }
        public String getBaseUrl() { return baseUrl; }
        public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }
        public int getTimeoutSeconds() { return timeoutSeconds; }
        public void setTimeoutSeconds(int timeoutSeconds) { this.timeoutSeconds = timeoutSeconds; }
    }
}
