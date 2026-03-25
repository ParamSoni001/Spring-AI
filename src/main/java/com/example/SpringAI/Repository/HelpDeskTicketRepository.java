package com.example.SpringAI.Repository;

import com.example.SpringAI.Entity.HelpDeskTicket;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HelpDeskTicketRepository extends MongoRepository<HelpDeskTicket,String> {
    List<HelpDeskTicket> findAllByUsername(String username);
}
