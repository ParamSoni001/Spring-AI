package com.example.SpringAI.Service;

import com.example.SpringAI.DTO.TicketRequest;
import com.example.SpringAI.Entity.HelpDeskTicket;
import com.example.SpringAI.Repository.HelpDeskTicketRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class HelpDeskTicketService {

    private final HelpDeskTicketRepository helpDeskTicketRepository;

    public HelpDeskTicketService(HelpDeskTicketRepository helpDeskTicketRepository){
        this.helpDeskTicketRepository=helpDeskTicketRepository;
    }

    public ResponseEntity<HelpDeskTicket> createTicket(TicketRequest ticketRequest, String username ){
        HelpDeskTicket helpDeskTicket = HelpDeskTicket
                .builder()
                .username(username)
                .issue(ticketRequest.issue())
                .status("OPEN")
                .createdAt(LocalDateTime.now())
                .eta(LocalDateTime.now().plusDays(7))
                .build();

        return ResponseEntity.ok(helpDeskTicketRepository.save(helpDeskTicket));
    }

    public ResponseEntity<List<HelpDeskTicket>> getTicketsByUsername(String username){
        return ResponseEntity.ok(helpDeskTicketRepository.findAllByUsername(username));
    }

}
