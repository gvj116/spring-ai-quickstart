package com.vijay.springai.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Bean
    public AiProperties aiProperties(
            @Value("${ai.system-prompt:You are a helpful assistant}") String systemPrompt,
            @Value("${ai.model:gpt-4o-mini}") String model,
            @Value("${ai.max-tokens:1000}") Integer maxTokens
    ) {
        return new AiProperties(systemPrompt, model, maxTokens);
    }

    public record AiProperties(String systemPrompt, String model, Integer maxTokens) {
    }
}
