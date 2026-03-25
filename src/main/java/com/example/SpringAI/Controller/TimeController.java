package com.example.SpringAI.Controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;

@RestController
@RequestMapping("/time")
public class TimeController {

    private final ChatClient anthropicTimeChatClient;

    TimeController(@Qualifier("anthropicTimeChatClient") ChatClient anthropicTimeChatClient){
        this.anthropicTimeChatClient = anthropicTimeChatClient;
    }

    @GetMapping("/get")
    public ResponseEntity<String> getCurrentTime(@RequestHeader("username") String username,
                                                @RequestParam("message") String message){
        String answer = anthropicTimeChatClient
                .prompt()
                .advisors(
                        a -> {
                            a.param(CONVERSATION_ID,username);
                        }
                )
                .user(message)
                .call()
                .content();

        return ResponseEntity.ok(answer);
    }

}
