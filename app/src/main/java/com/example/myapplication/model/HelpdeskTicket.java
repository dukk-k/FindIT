package com.example.myapplication.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "helpdesk_tickets")
public final class HelpdeskTicket {
    @PrimaryKey(autoGenerate = true) public final long id;
    public final long senderId;
    @NonNull public final String subject;
    @NonNull public final String message;
    @NonNull public final String status;
    @NonNull public final String reply;

    public HelpdeskTicket(long id, long senderId, String subject, String message, String status, String reply) {
        this.id = id;
        this.senderId = senderId;
        this.subject = subject;
        this.message = message;
        this.status = status;
        this.reply = reply;
    }
}
