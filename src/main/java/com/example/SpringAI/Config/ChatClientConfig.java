package com.example.SpringAI.Config;


import com.example.SpringAI.Repository.CustomMongoChatMemoryRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.google.genai.GoogleGenAiChatOptions;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

@Configuration
public class ChatClientConfig {


    @Bean
    public ChatClient googleGeminiChatClient(GoogleGenAiChatModel googleGenAiChatModel,
                                             @Qualifier("mongoChatMemoryRepository") CustomMongoChatMemoryRepository mongoChatMemoryRepository) {
        //return ChatClient.create(googleGenAiChatModel);
        ChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(mongoChatMemoryRepository)
                .maxMessages(20)
                .build();
        Advisor loggerAdvisor = new SimpleLoggerAdvisor();
        Advisor memoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory).build();
        ChatClient.Builder chatClientBuilder = ChatClient.builder(googleGenAiChatModel);

        GoogleGenAiChatOptions chatOptions = GoogleGenAiChatOptions
                .builder()
                .stopSequences(List.of("END"))
                .build();


        return chatClientBuilder
                .defaultAdvisors(List.of(memoryAdvisor, loggerAdvisor))
                .defaultOptions(chatOptions)
//                .defaultSystem("""
//                                You are an internal HR assistant. Your role is to help\s
//                                employees with questions related to HR policies, such as \s
//                                leave policies, working hours, benefits, and code of conduct.
//                                If a user asks for help with anything outside of these topics,\s
//                                kindly inform them that you can only assist with queries related to\s
//                                HR policies.
//                                """)
                .build();
    }

    @Bean
    public ChatClient ollamaChatClient(OllamaChatModel ollamaChatModel,
                                       @Qualifier("mongoChatMemoryRepository") CustomMongoChatMemoryRepository mongoChatMemoryRepository) {
        ChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(mongoChatMemoryRepository)
                .maxMessages(20)
                .build();
        Advisor loggerAdvisor = new SimpleLoggerAdvisor();
        Advisor memoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory).build();
        ChatClient.Builder chatClientBuilder = ChatClient.builder(ollamaChatModel);
        return chatClientBuilder
                .defaultAdvisors(List.of(loggerAdvisor, memoryAdvisor))
                .build();
    }
}