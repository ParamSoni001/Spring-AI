package com.example.SpringAI.Controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/stream")
public class StreamController {

    private final ChatClient googleGeminiChatClient;

    public StreamController(@Qualifier("googleGeminiChatClient") ChatClient googleGeminiChatClient){
        this.googleGeminiChatClient = googleGeminiChatClient;
    }

    @GetMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamResponse(@RequestParam("message") String message){
        return googleGeminiChatClient
                .prompt()
                .user(message)
                .stream()
                .content();
    }


}
