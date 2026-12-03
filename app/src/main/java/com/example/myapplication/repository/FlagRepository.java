package com.example.myapplication.repository;

import com.example.myapplication.model.ReportFlag;
import java.util.List;

public interface FlagRepository {
    long addFlag(ReportFlag flag);
    List<ReportFlag> myFlags(long user);
    List<ReportFlag> allFlags();
    ReportFlag flag(long id);
    boolean pendingFlag(long item, long user);
    int decide(long id, String status, String reason, long admin, long time);
    void resolveRemaining(long item, long admin, long time);
}
