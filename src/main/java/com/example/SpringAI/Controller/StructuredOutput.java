package com.example.SpringAI.Controller;


import com.example.SpringAI.DTO.Countries;
import com.example.SpringAI.DTO.CountryCities;
import org.springframework.ai.chat.client.ChatClient;

import org.springframework.ai.converter.ListOutputConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/structured-output")
public class StructuredOutput {

    private final ChatClient googleGeminiChatClient;

    public StructuredOutput(@Qualifier("googleGeminiChatClient") ChatClient googleGeminiChatClient){
        this.googleGeminiChatClient=googleGeminiChatClient;
    }

    @GetMapping("/chat")
    public ResponseEntity<Countries> structuredOutput(@RequestParam("message") String message){
        Countries countries = googleGeminiChatClient
                .prompt()
                .user(message)
                .call()
                .entity(Countries.class);

        return ResponseEntity.ok(countries);
    }

    @GetMapping("/chat-list")
    public ResponseEntity<List<String>> structuredOutputList(@RequestParam("message") String message){
        List<String> countries = googleGeminiChatClient
                .prompt()
                .user(message)
                .call()
                .entity(new ListOutputConverter());

        return ResponseEntity.ok(countries);
    }


    @GetMapping("/chat-bean-list")
    public ResponseEntity<List<CountryCities>> structuredOutputCountries(@RequestParam("message") String message){
        List<CountryCities> countries = googleGeminiChatClient
                .prompt()
                .user(message)
                .call()
                .entity(new ParameterizedTypeReference<List<CountryCities>>() {
                });

        return ResponseEntity.ok(countries);
    }


}
