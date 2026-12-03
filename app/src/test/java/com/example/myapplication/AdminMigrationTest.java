package com.example.myapplication;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import androidx.room.Room;
import com.example.myapplication.database.FindItDatabase;
import com.example.myapplication.database.RoomRepositories;
import com.example.myapplication.model.User;
import com.example.myapplication.repository.SessionStore;
import com.example.myapplication.service.AuthService;
import com.example.myapplication.utils.PasswordHasher;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.SQLiteMode;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
@SQLiteMode(SQLiteMode.Mode.NATIVE)
public final class AdminMigrationTest {
    @Test public void v1UpgradePreservesReportsAndCreatesDemoAdmin() {
        Context context = RuntimeEnvironment.getApplication();
        String name = "migration-" + UUID.randomUUID() + ".db";
        long userId;
        long reportId;
        FindItDatabase original = Room.databaseBuilder(context, FindItDatabase.class, name)
                .allowMainThreadQueries().build();
        try {
            RoomRepositories repositories = new RoomRepositories(original);
            userId = repositories.register("Akun Lama", "lama@kampus.test", "08123456789", "hash-lama");
            FindItDatabase.Report report = new FindItDatabase.Report();
            report.reporterId = userId;
            report.name = "Laporan lama";
            reportId = original.dao().insert(report);
        } finally {
            original.close();
        }

        // Replace the account table with the v1 definition while preserving the fixture rows.
        try (SQLiteDatabase db = context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null)) {
            db.setForeignKeyConstraintsEnabled(false);
            db.beginTransaction();
            try {
                db.execSQL("CREATE TEMP TABLE old_accounts AS "
                        + "SELECT id, name, email, phone, passwordHash FROM accounts");
                db.execSQL("DROP TABLE accounts");
                db.execSQL("CREATE TABLE accounts (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                        + "name TEXT NOT NULL, email TEXT NOT NULL, phone TEXT NOT NULL, passwordHash TEXT NOT NULL)");
                db.execSQL("CREATE UNIQUE INDEX index_accounts_email ON accounts (email)");
                db.execSQL("INSERT INTO accounts (id, name, email, phone, passwordHash) "
                        + "SELECT id, name, email, phone, passwordHash FROM old_accounts");
                db.execSQL("DROP TABLE old_accounts");
                db.execSQL("DROP TABLE report_flags");
                db.execSQL("DROP TABLE helpdesk_tickets");
                db.setVersion(1);
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
        }

        FindItDatabase upgraded = Room.databaseBuilder(context, FindItDatabase.class, name)
                .allowMainThreadQueries().addMigrations(FindItDatabase.ADD_ACCOUNT_ROLE, FindItDatabase.ADD_SUPPORT).build();
        try {
            RoomRepositories repositories = new RoomRepositories(upgraded);
            assertFalse(repositories.profile(userId).isAdmin());
            assertEquals("Laporan lama", upgraded.dao().report(reportId).name);
            AuthService auth = new AuthService(repositories, new MemorySession(),
                    new PasswordHasher(), DemoAdminConfig.PASSWORD_HASH);
            assertTrue(auth.initializeDemoAdmin());
            User admin = auth.login("admin@findit.test", "FindItDemo!26");
            assertTrue(admin.isAdmin());
            assertTrue(auth.initializeDemoAdmin());
            assertEquals(admin.id(), auth.current().id());
            assertThrows(IllegalArgumentException.class, () ->
                    auth.changePassword(admin, "FindItDemo!26", "sandi baru", "sandi baru"));
        } finally {
            upgraded.close();
            context.deleteDatabase(name);
        }
    }

    @Test public void reservedEmailCollisionDoesNotPromoteOrReplaceExistingUser() {
        Context context = RuntimeEnvironment.getApplication();
        FindItDatabase database = Room.inMemoryDatabaseBuilder(context, FindItDatabase.class)
                .allowMainThreadQueries().build();
        try {
            RoomRepositories repositories = new RoomRepositories(database);
            PasswordHasher passwords = new PasswordHasher();
            long id = repositories.register("Pengguna Lama", "admin@findit.test", "08123456789",
                    passwords.hash("sandi-lama-2026"));
            AuthService auth = new AuthService(repositories, new MemorySession(), passwords,
                    DemoAdminConfig.PASSWORD_HASH);
            assertFalse(auth.initializeDemoAdmin());
            assertEquals(id, auth.login("admin@findit.test", "sandi-lama-2026").id());
            assertFalse(auth.current().isAdmin());
            assertThrows(IllegalArgumentException.class, () -> auth.login("admin@findit.test", "FindItDemo!26"));
        } finally {
            database.close();
        }
    }

    private static final class MemorySession implements SessionStore {
        private long id;
        @Override public long read() { return id; }
        @Override public void save(long id) { this.id = id; }
        @Override public void clear() { id = 0; }
    }
}
