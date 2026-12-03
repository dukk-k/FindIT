package com.example.myapplication.service;

import com.example.myapplication.model.Item;
import com.example.myapplication.model.ReportFlag;
import com.example.myapplication.model.User;
import com.example.myapplication.repository.FlagRepository;
import com.example.myapplication.repository.ItemRepository;
import com.example.myapplication.repository.TransactionRunner;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import static com.example.myapplication.service.Validation.*;

public final class ModerationService {
    private final AuthService auth;
    private final ItemRepository items;
    private final FlagRepository flags;
    private final TransactionRunner transactions;
    private final Consumer<String> discardPhoto;

    public ModerationService(AuthService auth, ItemRepository items, FlagRepository flags,
                             TransactionRunner transactions, Consumer<String> discardPhoto) {
        this.auth = auth;
        this.items = items;
        this.flags = flags;
        this.transactions = transactions;
        this.discardPhoto = discardPhoto;
    }

    public long submit(long itemId, String reason) {
        String detail = required(reason, 2000, "Alasan aduan");
        return transactions.run(() -> {
            User sender = auth.requireUser();
            Item item = items.get(itemId);
            require(item != null, "Laporan barang sudah dihapus.");
            require(!flags.pendingFlag(itemId, sender.id()), "Aduan Anda masih menunggu tinjauan.");
            return flags.addFlag(new ReportFlag(0, itemId, sender.id(), item.name(), detail,
                    "Menunggu", "", 0, 0));
        });
    }

    public List<ReportFlag> list() {
        User actor = auth.requireUser();
        return actor.isAdmin() ? flags.allFlags() : flags.myFlags(actor.id());
    }

    public void review(long flagId, boolean accept, String decision) {
        String reason = required(decision, 2000, "Alasan keputusan");
        List<String> photos = transactions.run(() -> {
            User admin = auth.requireAdmin();
            ReportFlag flag = flags.flag(flagId);
            long now = System.currentTimeMillis();
            require(flag != null && flags.decide(flagId, accept ? "Diterima" : "Ditolak",
                    reason, admin.id(), now) == 1, "Aduan sudah ditangani.");
            return accept ? remove(flag.itemId, admin.id(), now) : Collections.<String>emptyList();
        });
        photos.forEach(discardPhoto);
    }

    public void deleteReport(long id) {
        transactions.run(() -> remove(id, auth.requireAdmin().id(), System.currentTimeMillis()))
                .forEach(discardPhoto);
    }

    private List<String> remove(long item, long admin, long time) {
        flags.resolveRemaining(item, admin, time);
        return items.deleteWithRelatedData(item);
    }
}
