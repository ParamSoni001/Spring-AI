package com.example.SpringAI.Controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/prompt-stuffing")
public class PromptStuffingController {

    private final ChatClient googleGeminiChatClient;
    private final ChatClient ollamaChatClient;

    public PromptStuffingController(@Qualifier("googleGeminiChatClient") ChatClient googleGeminiChatClient,
                                    @Qualifier("ollamaChatClient") ChatClient ollamaChatClient){
        this.googleGeminiChatClient=googleGeminiChatClient;
        this.ollamaChatClient=ollamaChatClient;
    }

    @Value("classpath:/promptTemplates/systemPromptTemplate.st")
    Resource systemPromptTemplate;
    @GetMapping("/gemini-chat")
    public String geminiChat(@RequestParam("message") String message){
        return googleGeminiChatClient
                .prompt()
                .system(systemPromptTemplate)
                .user(message)
                .call()
                .content();
    }

    @GetMapping("/ollama-chat")
    public String ollamaChat(@RequestParam("message") String message){
        return ollamaChatClient
                .prompt()
                .system(systemPromptTemplate)
                .user(message)
                .call()
                .content();
    }
}
