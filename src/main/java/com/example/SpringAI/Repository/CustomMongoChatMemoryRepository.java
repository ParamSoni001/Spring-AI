package com.example.SpringAI.Repository;

import com.example.SpringAI.Entity.ChatRecordEntity;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ExecutableFindOperation;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Repository("mongoChatMemoryRepository")
public class CustomMongoChatMemoryRepository implements ChatMemoryRepository {

    private static final Logger logger = LoggerFactory.getLogger(CustomMongoChatMemoryRepository.class);
    private final MongoTemplate mongoTemplate;

    public CustomMongoChatMemoryRepository(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<String> findConversationIds() {
        return mongoTemplate.query(ChatRecordEntity.class)
                .distinct("username")
                .as(String.class)
                .all();
    }

    @Override
    public List<Message> findByConversationId(String conversationId) {
        ExecutableFindOperation.TerminatingFind<ChatRecordEntity> messages = this.mongoTemplate
                .query(ChatRecordEntity.class)
                .matching(Query.query(
                        Criteria.where("username")
                                .is(conversationId))
                                .with(Sort.by
                                        (new String[]{"timeStamp"})
                                        .descending()
                                )
                );

        return messages.stream()
                .map(CustomMongoChatMemoryRepository::mapMessage)
                .collect(Collectors.toList());
    }

    @Override
    public void saveAll(String conversationId, List<Message> messages) {
        // remove previous messages for this conversation (username)
        mongoTemplate.remove(Query.query(Criteria.where("username").is(conversationId)), ChatRecordEntity.class);

        List<ChatRecordEntity> docs = messages.stream().map(msg -> {
            ChatRecordEntity e = new ChatRecordEntity();
            e.setUsername(conversationId);
            e.setContent(msg.getText());
            e.setType(msg.getMessageType().getValue());
            e.setTimeStamp(Instant.now());
            return e;
        }).collect(Collectors.toList());

        if (!docs.isEmpty()) {
            mongoTemplate.insert(docs, ChatRecordEntity.class);
        }
    }

    @Override
    public void deleteByConversationId(String conversationId) {
        mongoTemplate.remove(Query.query(Criteria.where("username").is(conversationId)), ChatRecordEntity.class);
    }


    public static Message mapMessage(ChatRecordEntity chatRecordEntity) {
        Object var10000;
        switch (chatRecordEntity.getType()) {
            case "user":
                var10000 = UserMessage.builder().text(chatRecordEntity.getContent()).build();
                break;
            case "assistant":
                var10000 = AssistantMessage.builder().content(chatRecordEntity.getContent()).build();
                break;
            case "system":
                var10000 = SystemMessage.builder().text(chatRecordEntity.getContent()).build();
                break;
            default:
                logger.warn("Unsupported message type: {}", chatRecordEntity.getType());
                throw new IllegalStateException("Unsupported message type: " + chatRecordEntity.getType());
        }

        return (Message) var10000;
    }

}
