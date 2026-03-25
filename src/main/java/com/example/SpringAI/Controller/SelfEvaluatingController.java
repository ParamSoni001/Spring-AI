package com.example.SpringAI.Controller;

import com.example.SpringAI.Exception.InvalidAnswerException;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.evaluation.FactCheckingEvaluator;
import org.springframework.ai.evaluation.EvaluationRequest;
import org.springframework.ai.evaluation.EvaluationResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/evaluated")
public class SelfEvaluatingController {

    private final ChatClient ollamaChatClient;
    private final ChatClient ollamaBespoke;

    private final FactCheckingEvaluator factCheckingEvaluator;

    SelfEvaluatingController(@Qualifier("ollamaChatClient") ChatClient ollamaChatClient,
                             @Qualifier("ollamaBespoke") ChatClient ollamaBespoke,
                             FactCheckingEvaluator factCheckingEvaluator){
        this.ollamaChatClient=ollamaChatClient;
        this.ollamaBespoke=ollamaBespoke;
        this.factCheckingEvaluator = factCheckingEvaluator;
    }

    @Retryable(retryFor = InvalidAnswerException.class, maxAttempts = 2)
    @GetMapping("/chat")
    public String ollamaChat(@RequestParam("message") String message){
        String response = ollamaChatClient
                .prompt()
                .user(message)
                .call()
                .content();
        validateResponse(message,"Capital of India is China");
        return response;
    }

    private void validateResponse(String message, String answer){
        EvaluationRequest evaluationRequest = new EvaluationRequest(message,answer);
        EvaluationResponse evaluationResponse = factCheckingEvaluator.evaluate(evaluationRequest);
        if (!evaluationResponse.isPass()){
            throw new InvalidAnswerException(message,answer);
        }
    }

    @Recover
    public String recover(InvalidAnswerException exception){
        return "I am sorry.I couldn't answer your question.Please try rephrasing it.";
    }

}
