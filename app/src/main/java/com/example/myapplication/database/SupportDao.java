package com.example.myapplication.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.myapplication.model.HelpdeskTicket;
import com.example.myapplication.model.ReportFlag;
import com.example.myapplication.repository.FlagRepository;
import com.example.myapplication.repository.TicketRepository;
import java.util.List;

@Dao
public interface SupportDao extends FlagRepository, TicketRepository {
    @Override
    @Insert
    long addFlag(ReportFlag flag);

    @Override
    @Query("SELECT * FROM report_flags WHERE senderId=:user ORDER BY id DESC")
    List<ReportFlag> myFlags(long user);

    @Override
    @Query("SELECT * FROM report_flags ORDER BY id DESC")
    List<ReportFlag> allFlags();

    @Override
    @Query("SELECT * FROM report_flags WHERE id=:id")
    ReportFlag flag(long id);

    @Override
    @Query("SELECT EXISTS(SELECT 1 FROM report_flags WHERE itemId=:item AND senderId=:user AND status='Menunggu')")
    boolean pendingFlag(long item, long user);

    @Override
    @Query("UPDATE report_flags SET status=:status, decision=:reason, reviewerId=:admin, reviewedAt=:time WHERE id=:id AND status='Menunggu'")
    int decide(long id, String status, String reason, long admin, long time);

    @Override
    @Query("UPDATE report_flags SET status='Ditutup', decision='Laporan barang telah dihapus oleh admin.', reviewerId=:admin, reviewedAt=:time WHERE itemId=:item AND status='Menunggu'")
    void resolveRemaining(long item, long admin, long time);

    @Override
    @Insert
    long addTicket(HelpdeskTicket ticket);

    @Override
    @Query("SELECT * FROM helpdesk_tickets WHERE senderId=:user ORDER BY id DESC")
    List<HelpdeskTicket> myTickets(long user);

    @Override
    @Query("SELECT * FROM helpdesk_tickets ORDER BY id DESC")
    List<HelpdeskTicket> allTickets();

    @Override
    @Query("UPDATE helpdesk_tickets SET status='Diproses', reply=:reply WHERE id=:id AND status='Terbuka'")
    int answer(long id, String reply);

    @Override
    @Query("UPDATE helpdesk_tickets SET status='Selesai' WHERE id=:id AND status='Diproses'")
    int close(long id);
}
