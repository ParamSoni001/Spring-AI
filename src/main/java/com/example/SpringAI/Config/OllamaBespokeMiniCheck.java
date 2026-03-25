package com.example.SpringAI.Config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OllamaBespokeMiniCheck {


    @Bean
    public ChatClient ollamaBespoke(OllamaChatModel ollamaChatModel){
        ChatClient.Builder chatClientBuilder = ChatClient.builder(ollamaChatModel);
        OllamaChatOptions ollamaChatOptions = OllamaChatOptions
                .builder()
                .model("bespoke-minicheck")
                .build();

        return chatClientBuilder
                .defaultOptions(ollamaChatOptions)
                .build();

    }
}
