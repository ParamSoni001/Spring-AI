package com.example.SpringAI.Tools;

import com.example.SpringAI.DTO.TicketRequest;
import com.example.SpringAI.Entity.HelpDeskTicket;
import com.example.SpringAI.Service.HelpDeskTicketService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class HelpDeskTools {

    private static final Logger logger = LoggerFactory.getLogger(HelpDeskTools.class);

    private final HelpDeskTicketService helpDeskTicketService;

    @Tool(name = "createTicket", description = "Create the Support Ticket")
    String createNewTicket(@ToolParam(description = "Details to create a Support Ticket")
                        TicketRequest ticketRequest, ToolContext toolContext){
        String username = (String) toolContext.getContext().get("username");
        logger.info("Creating support ticket for user : {} with details : {}",username,ticketRequest);
        ResponseEntity<HelpDeskTicket> response = helpDeskTicketService.createTicket(ticketRequest,username);
        logger.info("Ticket created successfully");
        HelpDeskTicket savedTicket = response.getBody();
        return "Ticket #" + savedTicket.getId() + " created successfully for user " + savedTicket.getUsername();

    }

    @Tool(name="getTickets", description = "Get the Tickets by Username")
    List<HelpDeskTicket> getTicketsStatus(ToolContext toolContext){
        String username = (String) toolContext.getContext().get("username");
        logger.info("Fetching tickets for user {}",username);
        ResponseEntity<List<HelpDeskTicket>> response = helpDeskTicketService.getTicketsByUsername(username);
        logger.info("Found {} tickets for user {}",response.getBody().size(),username);
        return response.getBody();
    }

}
