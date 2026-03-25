package com.example.SpringAI.Config;

import com.example.SpringAI.Advisor.TokenUsageAuditAdvisor;
import com.example.SpringAI.Repository.CustomMongoChatMemoryRepository;
import com.example.SpringAI.Tools.HelpDeskTools;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.util.List;

@Configuration
public class HelpDeskChatClient {



    @Value("classpath:/promptTemplates/helpDeskSystemPromptTemplate.st")
    Resource systemPromptTemplate;

    @Bean
    public ChatClient anthropicChatClient(AnthropicChatModel anthropicChatModel, HelpDeskTools helpDeskTools,
                                          @Qualifier("mongoChatMemoryRepository") CustomMongoChatMemoryRepository mongoChatMemoryRepository){
        ChatClient.Builder chatClient = ChatClient.builder(anthropicChatModel);
        ChatMemory chatMemory = MessageWindowChatMemory
                .builder()
                .chatMemoryRepository(mongoChatMemoryRepository)
                .maxMessages(20)
                .build();
        Advisor tokenAdvisor = new TokenUsageAuditAdvisor();
        Advisor loggerAdvisor = new SimpleLoggerAdvisor();
        Advisor memoryAdvisor = MessageChatMemoryAdvisor
                .builder(chatMemory)
                .build();
        return chatClient
                .defaultSystem(systemPromptTemplate)
                .defaultAdvisors(List.of(tokenAdvisor,loggerAdvisor,memoryAdvisor))
                .defaultTools(helpDeskTools)
                .build();
    }
}
