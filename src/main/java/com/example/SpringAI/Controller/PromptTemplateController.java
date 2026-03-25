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
@RequestMapping("/prompt")
public class PromptTemplateController {

    private final ChatClient googleGeminiChatClient;

    public PromptTemplateController(@Qualifier("googleGeminiChatClient") ChatClient googleGeminiChatClient){
        this.googleGeminiChatClient =googleGeminiChatClient;
    }


    @Value("classpath:/promptTemplates/userPromptTemplate.st")
    Resource userPromptTemplate;
    @GetMapping("/email-chat")
    public String emailChat(@RequestParam("customerName") String customerName,
                            @RequestParam("customerMessage") String customerMessgae
                            ){
        return googleGeminiChatClient.
                prompt()
                .system("""
                                You are professional customer service assistant which helps drafting email
                                responses to improve the productivity of the customer support team
                                """)
                .user(promptTemplateSpec -> //It is consumer interface
                        promptTemplateSpec.text(userPromptTemplate)
                                .param("customerName",customerName)
                                .param("customerMessage",customerMessgae))
                .call()
                .content();
    }
}
