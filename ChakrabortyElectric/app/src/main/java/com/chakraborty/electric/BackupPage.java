package com.chakraborty.electric;

import android.content.Intent;
import android.widget.LinearLayout;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

final class BackupPage implements Page {
    @Override
    public String title() {
        return "Backup and export";
    }

    @Override
    public void build(MainActivity app, LinearLayout content) {
        content.addView(Ui.text(app, "Your bills are stored on this phone. Save a backup often, "
                + "for example to Google Drive.", 16, Ui.DARK));
        content.addView(Ui.button(app, "Save backup", () -> {
            Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT)
                    .addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("application/json")
                    .putExtra(Intent.EXTRA_TITLE, "ChakrabortyElectric-" + Ui.today() + ".json");
            app.startActivityForResult(i, MainActivity.SAVE_BACKUP);
        }));
        content.addView(Ui.button(app, "Restore backup", () -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT)
                    .addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("*/*");
            app.startActivityForResult(i, MainActivity.OPEN_BACKUP);
        }));
        content.addView(Ui.button(app, "Export to Excel (CSV)", () -> export(app)));
    }

    private void export(MainActivity app) {
        List<Bill> bills = app.db.bills();
        int most = 0;
        for (Bill b : bills) most = Math.max(most, b.payments.size());

        StringBuilder csv = new StringBuilder("\uFEFFCustomer,Phone,Bill Name,Total Amount,Your Amount");
        for (int i = 1; i <= most; i++) csv.append(",Paid date ").append(i).append(",Paid amount ").append(i);
        csv.append(",Remaining Due\n");
        for (Bill b : bills) {
            csv.append(cell(b.customer)).append(',').append(cell(b.phone)).append(',')
                    .append(cell(b.name)).append(',').append(Money.plain(b.total)).append(',')
                    .append(Money.plain(b.yours));
            for (int i = 0; i < most; i++) {
                if (i < b.payments.size()) {
                    Bill.Payment p = b.payments.get(i);
                    csv.append(',').append(p.date).append(',').append(Money.plain(p.amount));
                } else {
                    csv.append(",,");
                }
            }
            csv.append(',').append(Money.plain(b.due())).append('\n');
        }

        try {
            File file = ShareProvider.file(app, "bills-" + Ui.today() + ".csv");
            try (FileOutputStream out = new FileOutputStream(file)) {
                out.write(csv.toString().getBytes(StandardCharsets.UTF_8));
            }
            Intent i = ShareProvider.shareIntent(file, "text/csv");
            app.startActivity(Intent.createChooser(i, "Share bill sheet"));
        } catch (Exception e) {
            Ui.toast(app, "Export failed: " + e.getMessage());
        }
    }

    /** Quote text, and stop spreadsheet apps treating it as a formula. */
    private static String cell(String s) {
        if (!s.isEmpty() && "=+-@".indexOf(s.charAt(0)) >= 0) s = "'" + s;
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
