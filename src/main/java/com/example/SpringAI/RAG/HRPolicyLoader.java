package com.example.SpringAI.RAG;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;



@Component
public class HRPolicyLoader {

    private final VectorStore vectorStore;
    private final MongoTemplate mongoTemplate;

    public HRPolicyLoader(VectorStore vectorStore, MongoTemplate mongoTemplate){
        this.vectorStore=vectorStore;
        this.mongoTemplate=mongoTemplate;
    }

    @Value("classpath:SmartDocs-Leave policy.pdf")
    Resource policyFile;

    //@PostConstruct
    public void loadPDF(){

        TikaDocumentReader tikaDocumentReader = new TikaDocumentReader(policyFile);
        List<Document> docs = tikaDocumentReader
                .get()
                .stream()
                .map(
                        doc -> doc.mutate()
                                .metadata("source","hr")
                                .build()
                )
                .toList();
        TextSplitter textSplitter = TokenTextSplitter
                .builder()
                .withChunkSize(100)
                .withMaxNumChunks(200)
                .build();
        vectorStore.add(textSplitter.split(docs));
    }

    @PreDestroy
    public void flushDB(){
        Query query = new Query(
                Criteria.where("metadata.source").is("hr")
                );
        mongoTemplate.remove(query,"vector_store");
    }
}
