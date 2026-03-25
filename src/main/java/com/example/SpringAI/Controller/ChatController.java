package com.example.SpringAI.Controller;

import com.example.SpringAI.Advisor.TokenUsageAuditAdvisor;
import com.example.SpringAI.Repository.CustomMongoChatMemoryRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;

@RestController
@RequestMapping("/api")
public class ChatController {


    private final ChatClient googleGeminiChatClient;
    private final ChatClient ollamaChatClient;
    private final CustomMongoChatMemoryRepository customMongoChatMemoryRepository;


    public ChatController(@Qualifier("googleGeminiChatClient") ChatClient googleGeminiChatClient,
                          @Qualifier("ollamaChatClient") ChatClient ollamaChatClient,
                          CustomMongoChatMemoryRepository customMongoChatMemoryRepository){
        this.googleGeminiChatClient=googleGeminiChatClient;
        this.ollamaChatClient=ollamaChatClient;
        this.customMongoChatMemoryRepository=customMongoChatMemoryRepository;
    }

    @GetMapping("/gemini-chat")
    public String geminiChat(@RequestHeader("username") String username,
            @RequestParam("message") String message){
        return googleGeminiChatClient.
                prompt()
                .system("""
                                You are an internal HR assistant. Your role is to help\s
                                employees with questions related to HR policies, such as \s
                                leave policies, working hours, benefits, and code of conduct.
                                If a user asks for help with anything outside of these topics,\s
                                Politely inform them that you can only assist with queries related to\s
                                HR policies.
                                """)
                .user(message)
                .advisors(
                        advisorSpec -> {
                            advisorSpec.param(CONVERSATION_ID,username);
                            advisorSpec.advisors(new TokenUsageAuditAdvisor());
                        }
                )
                .call()
                .content();
    }

    @GetMapping("/test")
    public List<Message> test(@RequestParam String username){
        return customMongoChatMemoryRepository.findByConversationId(username);
    }

    @GetMapping("/ollama-chat")
    public String ollamaChat(@RequestHeader("username") String username,
            @RequestParam("message") String message){
        return ollamaChatClient.
                prompt()
                .user(message)
                .advisors(
                        advisorSpec -> {
                            advisorSpec.param(CONVERSATION_ID,username);
                            advisorSpec.advisors(new TokenUsageAuditAdvisor());
                        }
                )
                .call()
                .content();
    }
}
