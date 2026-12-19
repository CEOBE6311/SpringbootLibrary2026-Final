package com.library.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "ai")
public class AiProperties {

    /** 是否启用大模型；关闭后业务自动降级。 */
    private boolean enabled = true;

    /** OpenAI 兼容接口地址，例如 https://api.deepseek.com 或 http://localhost:11434/v1。 */
    private String baseUrl = "https://api.deepseek.com";

    /** 只从后端环境变量读取，禁止写入前端或仓库。 */
    private String apiKey = "";

    /** 用户指定默认模型；不同服务商可通过 AI_MODEL 覆盖。 */
    private String model = "dsfv4.1";

    private int timeoutSeconds = 30;

    private int maxCatalogBooks = 200;

    public boolean configured() {
        return enabled && apiKey != null && !apiKey.isBlank();
    }
}
