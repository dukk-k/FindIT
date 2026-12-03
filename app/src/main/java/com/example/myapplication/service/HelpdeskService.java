package com.example.myapplication.service;

import com.example.myapplication.model.HelpdeskTicket;
import com.example.myapplication.model.User;
import com.example.myapplication.repository.TicketRepository;
import java.util.List;
import static com.example.myapplication.service.Validation.*;

public final class HelpdeskService {
    private final AuthService auth;
    private final TicketRepository tickets;

    public HelpdeskService(AuthService auth, TicketRepository tickets) {
        this.auth = auth;
        this.tickets = tickets;
    }

    public long open(String subject, String message) {
        User sender = auth.requireUser();
        return tickets.addTicket(new HelpdeskTicket(0, sender.id(),
                required(subject, 120, "Ringkasan masalah"), required(message, 2000, "Detail masalah"), "Terbuka", ""));
    }

    public List<HelpdeskTicket> list() {
        User actor = auth.requireUser();
        return actor.isAdmin() ? tickets.allTickets() : tickets.myTickets(actor.id());
    }

    public void reply(long id, String text) {
        auth.requireAdmin();
        require(tickets.answer(id, required(text, 2000, "Balasan")) == 1, "Tiket ini sudah diproses.");
    }

    public void close(long id) {
        auth.requireAdmin();
        require(tickets.close(id) == 1, "Hanya tiket yang sudah dibalas yang bisa ditutup.");
    }
}
