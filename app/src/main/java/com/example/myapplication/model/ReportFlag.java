package com.example.myapplication.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "report_flags")
public final class ReportFlag {
    @PrimaryKey(autoGenerate = true) public final long id;
    public final long itemId;
    public final long senderId;
    @NonNull public final String itemName;
    @NonNull public final String reason;
    @NonNull public final String status;
    @NonNull public final String decision;
    public final long reviewerId;
    public final long reviewedAt;

    public ReportFlag(long id, long itemId, long senderId, String itemName, String reason, String status, String decision, long reviewerId, long reviewedAt) {
        this.id = id;
        this.itemId = itemId;
        this.senderId = senderId;
        this.itemName = itemName;
        this.reason = reason;
        this.status = status;
        this.decision = decision;
        this.reviewerId = reviewerId;
        this.reviewedAt = reviewedAt;
    }
}
