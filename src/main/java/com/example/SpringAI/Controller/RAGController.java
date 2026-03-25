package com.example.SpringAI.Controller;

import com.example.SpringAI.RAG.WebSearchDocumentRetriever;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;

@RestController
@RequestMapping("/rag")
public class RAGController {

    private final ChatClient ollamaChatClient;
    private final VectorStore vectorStore;
    private final ChatClient webSearchRAGChatClient;
    private final WebSearchDocumentRetriever webSearchDocumentRetriever;


    public RAGController(@Qualifier("ollamaChatClient") ChatClient ollamaChatClient,
                         VectorStore vectorStore,
                         @Qualifier("webSearchRAGChatClient") ChatClient webSearchRAGChatClient,
                         WebSearchDocumentRetriever webSearchDocumentRetriever){
        this.ollamaChatClient=ollamaChatClient;
        this.vectorStore=vectorStore;
        this.webSearchRAGChatClient=webSearchRAGChatClient;
        this.webSearchDocumentRetriever=webSearchDocumentRetriever;
    }

    @Value("classpath:/promptTemplates/systemPromptRandomDataTemplate.st")
    Resource promptTemplate;

    @Value("classpath:/promptTemplates/hrSystemPromptTemplate.st")
    Resource hrPromptTemplate;

    @Value("classpath:/promptTemplates/webSearchSystemPromptTemplate.st")
    Resource webSearchPromptTemplate;

    @GetMapping("/random-chat")
    public org.springframework.http.ResponseEntity<String> randomChat(@RequestHeader("username") String username,
                                                              @RequestParam("message") String message){
        SearchRequest searchRequest = SearchRequest
                .builder()
                .query(message)
                .filterExpression("source=='random'")
                .topK(5)
                .similarityThreshold(0.5)
                .build();

        List<Document> similarDocs = vectorStore.similaritySearch(searchRequest);
        System.out.println("---------------------------");
        System.out.println(similarDocs);
        System.out.println("---------------------------");

        String similarContext = similarDocs.stream()
                .map(Document::getText)
                .collect(Collectors.joining(System.lineSeparator()));

        String answer = ollamaChatClient
                .prompt()
                .system(
                        promptSystemSpec -> promptSystemSpec.text(promptTemplate)
                                .param("documents",similarContext)
                )
                .advisors(a-> {
                    a.param(CONVERSATION_ID,username);
                })
                .user(message)
                .call()
                .content();

        return ResponseEntity.ok(answer);
    }


    @GetMapping("/random-chat-pdf")
    public org.springframework.http.ResponseEntity<String> randomChatPDF(@RequestHeader("username") String username,
                                                                      @RequestParam("message") String message){
        SearchRequest searchRequest = SearchRequest
                .builder()
                .query(message)
                .topK(6)
                .similarityThreshold(0.5)
                .filterExpression("source=='hr'")
                .build();

        List<Document> similarDocs = vectorStore.similaritySearch(searchRequest);

        String similarContext = similarDocs.stream()
                .map(Document::getText)
                .collect(Collectors.joining(System.lineSeparator()));

        String answer = ollamaChatClient
                .prompt()
                .system(
                        promptSystemSpec -> promptSystemSpec.text(hrPromptTemplate)
                                .param("documents",similarContext)
                )
                .advisors(a-> {
                    a.param(CONVERSATION_ID,username);
                })
                .user(message)
                .call()
                .content();

        return ResponseEntity.ok(answer);
    }

    @GetMapping("/web-search/chat")
    public ResponseEntity<String> webSearchChat(@RequestHeader("username") String username,
                                                @RequestParam("message") String message){
        // Retrieve documents from web search
        List<Document> webSearchDocs = webSearchDocumentRetriever.retrieve(Query.builder().text(message).build());

        // Extract text content from documents
        String documentsContext = webSearchDocs.stream()
                .map(Document::getText)
                .collect(Collectors.joining(System.lineSeparator()));

        // Call the chat client with system prompt containing the retrieved documents
        String answer = webSearchRAGChatClient
                .prompt()
                .system(systemSpec -> systemSpec.text(webSearchPromptTemplate)
                        .param("documents", documentsContext))
                .advisors(a->a.param(CONVERSATION_ID,username))
                .user(message)
                .call()
                .content();

        return ResponseEntity.ok(answer);

    }

}
