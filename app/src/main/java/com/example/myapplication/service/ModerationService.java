package com.example.myapplication.service;

import com.example.myapplication.model.User;
import com.example.myapplication.repository.ItemRepository;
import java.util.function.Consumer;
import static com.example.myapplication.service.Validation.require;

public final class ModerationService {
    private final AuthService auth;
    private final ItemRepository items;
    private final Consumer<String> discardPhoto;

    public ModerationService(AuthService auth, ItemRepository items, Consumer<String> discardPhoto) {
        this.auth = auth;
        this.items = items;
        this.discardPhoto = discardPhoto;
    }

    public void deleteReport(long id) {
        User actor = auth.current();
        require(actor != null && actor.isAdmin(), "Hanya admin yang dapat menghapus laporan.");
        items.deleteWithRelatedData(id).forEach(discardPhoto);
    }
}
