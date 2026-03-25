package com.example.SpringAI.Config;

import com.example.SpringAI.Advisor.TokenUsageAuditAdvisor;
import com.example.SpringAI.RAG.PIIMaskingDocumentPostProcessor;
import com.example.SpringAI.RAG.WebSearchDocumentRetriever;
import com.example.SpringAI.Repository.CustomMongoChatMemoryRepository;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.preretrieval.query.transformation.TranslationQueryTransformer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.util.List;

@Configuration
public class WebSearchRAGChatClientConfig {

    @Bean
    public WebSearchDocumentRetriever webSearchDocumentRetriever(RestClient.Builder restClientBuilder){
        return WebSearchDocumentRetriever
                .builder()
                .restClientBuilder(restClientBuilder)
                .maxResults(5)
                .build();
    }



    @Bean("webSearchRAGChatClient")
    public ChatClient anthropicChatClient(AnthropicChatModel anthropicChatModel, RestClient.Builder restClientBuilder,
                                          @Qualifier("mongoChatMemoryRepository") CustomMongoChatMemoryRepository mongoChatMemoryRepository){
        ChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(mongoChatMemoryRepository)
                .maxMessages(20)
                .build();
        Advisor loggerAdvisor = new SimpleLoggerAdvisor();
        Advisor tokenUsageAdvisor = new TokenUsageAuditAdvisor();
        Advisor memoryAdvisor = MessageChatMemoryAdvisor
                .builder(chatMemory)
                .build();
        ChatClient.Builder chatClientBuilder = ChatClient.builder(anthropicChatModel);
        var webSearchRAGAdvisor = RetrievalAugmentationAdvisor
                .builder()
                .queryTransformers(TranslationQueryTransformer
                        .builder()
                        .chatClientBuilder(chatClientBuilder.clone())
                        .targetLanguage("english")
                        .build()
                )
                .documentRetriever(
                        WebSearchDocumentRetriever
                                .builder()
                                .restClientBuilder(restClientBuilder)
                                .maxResults(5)
                                .build()
                )
                .documentPostProcessors(PIIMaskingDocumentPostProcessor.builder())
                .build();

        return chatClientBuilder
                .defaultAdvisors(List.of(loggerAdvisor,memoryAdvisor,tokenUsageAdvisor))
                .build();

    }
}
