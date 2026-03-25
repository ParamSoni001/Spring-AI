package com.example.SpringAI;

import com.example.SpringAI.Controller.ChatController;
import com.example.SpringAI.Controller.PromptStuffingController;
import org.assertj.core.api.Assert;
import org.junit.jupiter.api.*;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.evaluation.FactCheckingEvaluator;
import org.springframework.ai.chat.evaluation.RelevancyEvaluator;
import org.springframework.ai.document.Document;
import org.springframework.ai.evaluation.EvaluationRequest;
import org.springframework.ai.evaluation.EvaluationResponse;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.Resource;
import org.springframework.test.context.TestPropertySource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;


@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS) //Same instance for every test cases
@TestPropertySource(
        properties = {
                "logging.level.org.springframework.ai=DEBUG"
        }
)
public class MultiModelApplicationTests {

    @Autowired
    private OllamaChatModel ollamaChatModel;

    @Autowired
    private ChatController chatController;

    @Autowired
    private PromptStuffingController promptStuffingController;

    private ChatClient chatClient;
    private RelevancyEvaluator relevancyEvaluator;
    private FactCheckingEvaluator factCheckingEvaluator;

    @Value("${test.relevancy.min-score:0.7}")
    private float minRelevancyScore;

    @Value("classpath:/promptTemplates/systemPromptTemplate.st")
    Resource hrPolicyTemplate;

   @BeforeEach
   void setup(){
        ChatClient.Builder chatClientBuilder = ChatClient
                .builder(ollamaChatModel)
                .defaultAdvisors(new SimpleLoggerAdvisor());
        this.chatClient = chatClientBuilder.build();
        this.relevancyEvaluator = new RelevancyEvaluator(chatClientBuilder);
        this.factCheckingEvaluator = FactCheckingEvaluator.builder(chatClientBuilder).build();
   }

    @Test
    @DisplayName("Should test the relevancy of output")
    @Timeout(value = 30)
    void evaluateChatControllerResponseRelevancy(){
        String question = "What is capital of New Zealand";
        String response = chatController.ollamaChat("Param", question);
        EvaluationRequest evaluationRequest = new EvaluationRequest(question,response);
        EvaluationResponse evaluationResponse = relevancyEvaluator.evaluate(evaluationRequest);

        Assertions.assertAll(
                () -> assertThat(response).isNotBlank(),
                () -> assertThat(evaluationResponse.isPass())
                        .withFailMessage("""
                                ========================================
                                The answer was not considered relevant.
                                Question : "%s"
                                Answer : "%s"
                                ========================================
                                """,question,response)
                        .isTrue(),
                () -> assertThat(evaluationResponse.getScore()).isGreaterThan(minRelevancyScore)
        );
    }

    @Test
    @DisplayName("Should test the fact of output")
    @Timeout(value = 100)
    void evaluateChatControllerResponseFact(){
        String question = "Who is the Prime Minister of India";
        String response = chatController.ollamaChat("Param", question);
        EvaluationRequest evaluationRequest = new EvaluationRequest(question,response);
        EvaluationResponse evaluationResponse = factCheckingEvaluator.evaluate(evaluationRequest);
        Assertions.assertAll(
                () -> assertThat(response).isNotBlank(),
                () -> assertThat(evaluationResponse.isPass())
                        .withFailMessage("""
                                ========================================
                                The answer was not considered factually correct.
                                Question : "%s"
                                Answer : "%s"
                                ========================================
                                """,question,response)
                        .isTrue()
        );
    }

    @Test
    @DisplayName("Should correctly evaluate factual response based on HR policy context (Prompt Stuffing)")
    @Timeout(100)
    void evaluateHrPolicyAnswerWithPromptStuffing() throws IOException {
       String question = "How many leaves do i get annually";
       String response = promptStuffingController.ollamaChat(question);
       String retrievedContext = hrPolicyTemplate.getContentAsString(StandardCharsets.UTF_8);
       EvaluationRequest evaluationRequest = new EvaluationRequest(
               question,
               List.of(new Document(retrievedContext)),
               response
       );

       EvaluationResponse evaluationResponse = factCheckingEvaluator.evaluate(evaluationRequest);

        Assertions.assertAll(
                () -> assertThat(response).isNotBlank(),
                () -> assertThat(evaluationResponse.isPass())
                        .withFailMessage("""
                                        ======================================================
                                        The response was not considered factually accurate.
                                        Question : %s
                                        Response : %s
                                        Context :%s
                                        ======================================================
                                       """,question,response,retrievedContext
                        )
                        .isTrue()
        );


    }
}
