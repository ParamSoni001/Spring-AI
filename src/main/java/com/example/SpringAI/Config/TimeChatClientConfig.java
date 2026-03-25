package com.example.SpringAI.Config;


import com.example.SpringAI.Advisor.TokenUsageAuditAdvisor;
import com.example.SpringAI.Repository.CustomMongoChatMemoryRepository;
import com.example.SpringAI.Tools.TimeTool;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

@Configuration
public class TimeChatClientConfig {

    @Bean
    public ChatClient anthropicTimeChatClient(AnthropicChatModel anthropicChatModel, TimeTool timeTool,
                                              @Qualifier("mongoChatMemoryRepository") CustomMongoChatMemoryRepository mongoChatMemoryRepository){
        ChatClient.Builder chatClient = ChatClient.builder(anthropicChatModel);
        ChatMemory chatMemory= MessageWindowChatMemory
                .builder()
                .chatMemoryRepository(mongoChatMemoryRepository)
                .maxMessages(20)
                .build();
        Advisor tokenAdvisor = new TokenUsageAuditAdvisor();
        Advisor chatMemoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory).build();
        Advisor loggerAdvisor = new SimpleLoggerAdvisor();
        return chatClient
                .defaultAdvisors(List.of(tokenAdvisor,loggerAdvisor,chatMemoryAdvisor))
                .defaultTools(timeTool)
                .build();
    }
}
