package com.example.myapplication.ui;

import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import androidx.appcompat.app.AlertDialog;
import com.example.myapplication.MainActivity;
import com.example.myapplication.R;
import com.example.myapplication.model.HelpdeskTicket;
import com.example.myapplication.model.Item;
import com.example.myapplication.model.ReportFlag;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Function;

public final class SupportScreens extends Screen {
    public SupportScreens(MainActivity host) { super(host); }

    public void flags() {
        boolean admin = host.user().isAdmin();
        View root = host.inflateScreen(R.layout.screen_support,
                host.getString(admin ? R.string.manage_flags : R.string.my_flags), true, false, false);
        LinearLayout list = root.findViewById(R.id.results);
        host.query(host.services().moderation::list, flags -> {
            if (flags.isEmpty()) message(list, "Belum ada aduan.");
            for (ReportFlag flag : flags) {
                entry(list, flag.itemName, flag.status, () -> showFlag(flag, admin));
            }
        });
    }

    public void reportFlag(Item item) {
        form("Laporkan " + item.name(), "Kirim aduan", new String[]{"Alasan aduan"}, values ->
                () -> host.services().moderation.submit(item.id(), values[0]),
                () -> host.go(MainActivity.Page.FLAGS));
    }

    private void showFlag(ReportFlag flag, boolean admin) {
        String detail = "Alasan aduan\n" + flag.reason + "\n\nStatus: " + flag.status;
        if (flag.reviewedAt != 0) detail += "\n\nKeputusan admin · " + date(flag.reviewedAt) + "\n" + flag.decision;
        AlertDialog.Builder dialog = new AlertDialog.Builder(host).setTitle(flag.itemName).setMessage(detail);
        if (admin && flag.status.equals("Menunggu")) {
            dialog.setNeutralButton("Lihat barang", (d, w) -> host.detail(flag.itemId))
                    .setNegativeButton("Tolak", (d, w) -> decide(flag, false))
                    .setPositiveButton("Terima", (d, w) -> decide(flag, true));
        } else {
            dialog.setPositiveButton("Tutup", null);
        }
        dialog.show();
    }

    private void decide(ReportFlag flag, boolean accept) {
        String title = accept ? "Hapus permanen " + flag.itemName + " beserta klaim dan fotonya?" : "Tolak aduan?";
        form(title, accept ? "Hapus laporan" : "Tolak aduan", new String[]{"Alasan keputusan"}, values -> () -> {
            host.services().moderation.review(flag.id, accept, values[0]);
            return null;
        }, host::refreshPage);
    }

    public void tickets() {
        boolean admin = host.user().isAdmin();
        View root = host.inflateScreen(R.layout.screen_support,
                host.getString(admin ? R.string.manage_tickets : R.string.helpdesk), true, false, false);
        if (!admin) {
            visible(root, R.id.new_ticket, true);
            button(root, R.id.new_ticket, v -> form("Buat tiket bantuan", "Kirim tiket",
                    new String[]{"Ringkasan masalah", "Detail masalah"}, values ->
                            () -> host.services().helpdesk.open(values[0], values[1]), host::refreshPage));
        }
        LinearLayout list = root.findViewById(R.id.results);
        host.query(host.services().helpdesk::list, tickets -> {
            if (tickets.isEmpty()) message(list, "Belum ada tiket.");
            for (HelpdeskTicket ticket : tickets) {
                entry(list, ticket.subject, ticket.status, () -> showTicket(ticket, admin));
            }
        });
    }

    private void showTicket(HelpdeskTicket ticket, boolean admin) {
        String detail = ticket.message + "\n\nStatus: " + ticket.status;
        if (!ticket.reply.isEmpty()) detail += "\n\nBalasan admin\n" + ticket.reply;
        AlertDialog.Builder dialog = new AlertDialog.Builder(host).setTitle(ticket.subject)
                .setMessage(detail).setNegativeButton("Kembali", null);
        if (admin && ticket.status.equals("Terbuka")) {
            dialog.setPositiveButton("Balas", (d, w) -> form("Balas tiket", "Kirim balasan",
                    new String[]{"Balasan admin"}, values -> () -> {
                        host.services().helpdesk.reply(ticket.id, values[0]);
                        return null;
                    }, host::refreshPage));
        } else if (admin && ticket.status.equals("Diproses")) {
            dialog.setPositiveButton("Tutup tiket", (d, w) -> host.submit(host.findViewById(R.id.results), () -> {
                host.services().helpdesk.close(ticket.id);
                return null;
            }, ignored -> host.refreshPage()));
        }
        dialog.show();
    }

    private void entry(LinearLayout list, String title, String status, Runnable open) {
        Button row = (Button) host.getLayoutInflater().inflate(R.layout.support_row, list, false);
        row.setText(host.getString(R.string.support_row_label, title, status));
        row.setOnClickListener(v -> open.run());
        list.addView(row);
    }

    private void form(String title, String action, String[] labels,
                      Function<String[], Callable<Object>> prepare, Runnable done) {
        LinearLayout fields = new LinearLayout(host);
        fields.setOrientation(LinearLayout.VERTICAL);
        int pad = host.dp(20);
        fields.setPadding(pad, pad, pad, 0);
        List<EditText> inputs = new ArrayList<>();
        for (String label : labels) {
            EditText field = (EditText) host.getLayoutInflater().inflate(R.layout.field_input, fields, false);
            field.setHint(label);
            fields.addView(field);
            inputs.add(field);
        }
        AlertDialog dialog = new AlertDialog.Builder(host).setTitle(title).setView(fields)
                .setNegativeButton("Batal", null).setPositiveButton(action, null).create();
        dialog.show();
        Button submit = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        submit.setOnClickListener(v -> {
            String[] values = new String[inputs.size()];
            for (int i = 0; i < inputs.size(); i++) values[i] = inputs.get(i).getText().toString();
            host.submit(submit, prepare.apply(values), result -> {
                dialog.dismiss();
                done.run();
            });
        });
    }
}
