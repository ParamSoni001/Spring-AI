package com.example.SpringAI.Entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "helpdesk_tickets")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HelpDeskTicket {

    @Id
    private String id;
    private String username;
    private String issue;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime eta;

}
