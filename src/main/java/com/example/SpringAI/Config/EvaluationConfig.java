package com.example.SpringAI.Config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.evaluation.FactCheckingEvaluator;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EvaluationConfig {

    @Bean
    FactCheckingEvaluator factCheckingEvaluator(OllamaChatModel ollamaChatModel){

        OllamaChatOptions ollamaChatOptions = OllamaChatOptions
                .builder()
                .model("bespoke-minicheck")
                .build();

        ChatClient.Builder chatClientBuilder = ChatClient
                .builder(ollamaChatModel)
                .defaultOptions(ollamaChatOptions);

        return FactCheckingEvaluator
                .builder(chatClientBuilder)
                .build();
    }

}
