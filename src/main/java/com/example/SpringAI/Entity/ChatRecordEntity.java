package com.example.SpringAI.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "ChatRecord")
@CompoundIndex(
        name="id_time-idx",
        def = "{'id':1,'timeStamp':-1}",
        unique = true
)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatRecordEntity {
    @Id
    private String id;
    private String username;
    private String content;
    private String type;
    private Instant timeStamp;

}
