package com.example.SpringAI.Controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;

@RestController
@RequestMapping("/help-desk")
public class HelpDeskController {

    private final ChatClient helpDeskChatClient;

    public HelpDeskController(@Qualifier("anthropicChatClient") ChatClient helpDeskChatClient){
        this.helpDeskChatClient=helpDeskChatClient;
    }

    @GetMapping("/chat")
    public ResponseEntity<String> helpdesk(@RequestHeader("username") String username,
                                           @RequestParam("message") String message){
        String answer = helpDeskChatClient
                .prompt()
                .advisors(
                        a ->
                                a.param(CONVERSATION_ID,username)
                )
                .user(message)
                .toolContext(Map.of("username",username))
                .call()
                .content();
        return ResponseEntity.ok(answer);
    }
}
