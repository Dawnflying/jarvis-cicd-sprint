package com.company.pm.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * DeepSeek AI配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "deepseek")
public class DeepSeekConfig {
    
    /**
     * API密钥
     */
    private String apiKey;
    
    /**
     * API地址
     */
    private String apiUrl = "https://api.deepseek.com/v1/chat/completions";
    
    /**
     * 模型名称
     */
    private String model = "deepseek-chat";
    
    /**
     * 温度参数
     */
    private Double temperature = 0.7;
    
    /**
     * 最大token数
     */
    private Integer maxTokens = 2000;
    
    /**
     * 是否流式输出
     */
    private Boolean stream = true;
}

