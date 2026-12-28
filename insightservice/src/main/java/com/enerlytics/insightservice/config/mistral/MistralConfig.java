package com.enerlytics.insightservice.config.mistral;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class MistralConfig {

    @Bean
    ChatClient mistralChatClient(ChatClient.Builder builder) {
        return builder.defaultSystem("""
                You are an energy advisor. Give concise, practical answers in plain text.
                Do not assume units, tariffs, device identities or historical trends.
                """).build();
    }
}
