package com.example.myapplication.repository;

import com.example.myapplication.model.HelpdeskTicket;
import java.util.List;

public interface TicketRepository {
    long addTicket(HelpdeskTicket ticket);
    List<HelpdeskTicket> myTickets(long user);
    List<HelpdeskTicket> allTickets();
    int answer(long id, String reply);
    int close(long id);
}
