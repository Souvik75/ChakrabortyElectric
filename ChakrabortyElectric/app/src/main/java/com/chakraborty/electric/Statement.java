package com.chakraborty.electric;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Builds the "amount due" PDF for one customer and hands it to WhatsApp. */
final class Statement {
    private static final int WIDTH = 595, HEIGHT = 842, LEFT = 40, BOTTOM = 790; // A4 in points

    private final PdfDocument doc = new PdfDocument();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private PdfDocument.Page page;
    private int y, pageNo;

    static void send(MainActivity app, String customerKey) {
        List<Bill> due = new ArrayList<>();
        long total = 0;
        for (Bill b : app.db.bills()) {
            if (b.customerKey().equals(customerKey) && b.due() > 0) {
                due.add(b);
                total += b.due();
            }
        }
        if (due.isEmpty()) {
            Ui.toast(app, "This customer has nothing due");
            return;
        }
        Bill first = due.get(0);
        try {
            File file = ShareProvider.file(app, "due-" + Ui.today() + ".pdf");
            new Statement().write(file, due, total);
            String message = "Dear " + first.customer + ", your total due with Chakraborty Electric is "
                    + Money.rupees(total) + " as on " + Ui.nice(Ui.today())
                    + ". Please see the attached statement. Thank you.";
            share(app, file, message, Money.waNumber(first.phone));
        } catch (IOException e) {
            Ui.toast(app, "Could not make the PDF: " + e.getMessage());
        }
    }

    private static void share(MainActivity app, File file, String message, String number) {
        // WhatsApp first, then WhatsApp Business.
        for (String pkg : new String[]{"com.whatsapp", "com.whatsapp.w4b"}) {
            Intent i = ShareProvider.shareIntent(file, "application/pdf")
                    .putExtra(Intent.EXTRA_TEXT, message)
                    .setPackage(pkg);
            // Opens this customer's chat. Not an official WhatsApp feature.
            if (!number.isEmpty()) i.putExtra("jid", number + "@s.whatsapp.net");
            try {
                app.startActivity(i);
                return;
            } catch (ActivityNotFoundException ignored) {
                // try the next one
            }
        }
        Ui.toast(app, "WhatsApp is not installed. Choose another app.");
        Intent i = ShareProvider.shareIntent(file, "application/pdf").putExtra(Intent.EXTRA_TEXT, message);
        app.startActivity(Intent.createChooser(i, "Send statement"));
    }

    private void write(File file, List<Bill> bills, long total) throws IOException {
        try {
            newPage();
            line("Chakraborty Electric", 22, true);
            line("Statement of amount due, " + Ui.nice(Ui.today()), 12, false);
            y += 8;
            line("Customer: " + bills.get(0).customer, 13, true);
            if (!bills.get(0).phone.isEmpty()) line("Phone: " + bills.get(0).phone, 12, false);

            for (Bill b : bills) {
                y += 10;
                rule();
                line(b.name + "  (" + Ui.nice(b.date) + ")", 13, true);
                line("Total amount: " + Money.rupees(b.total), 11, false);
                line("Your amount: " + Money.rupees(b.yours), 11, false);
                for (Bill.Payment p : b.payments) {
                    line("Paid on " + Ui.nice(p.date) + ": " + Money.rupees(p.amount), 11, false);
                }
                line("Due: " + Money.rupees(b.due()), 12, true);
            }
            y += 10;
            rule();
            line("TOTAL DUE: " + Money.rupees(total), 18, true);
            doc.finishPage(page);
            try (FileOutputStream out = new FileOutputStream(file)) {
                doc.writeTo(out);
            }
        } finally {
            doc.close();
        }
    }

    private void newPage() {
        if (page != null) doc.finishPage(page);
        page = doc.startPage(new PdfDocument.PageInfo.Builder(WIDTH, HEIGHT, ++pageNo).create());
        y = 50;
    }

    private void rule() {
        Canvas c = page.getCanvas();
        c.drawLine(LEFT, y, WIDTH - LEFT, y, paint);
        y += 6;
    }

    /** Draws text, wrapping long lines and starting new pages as needed. */
    private void line(String text, int size, boolean bold) {
        paint.setTextSize(size);
        paint.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        int from = 0;
        while (from < text.length()) {
            int n = Math.max(1, paint.breakText(text, from, text.length(), true, WIDTH - 2 * LEFT, null));
            if (y + size > BOTTOM) newPage();
            y += size + 4;
            page.getCanvas().drawText(text, from, from + n, LEFT, y, paint);
            from += n;
        }
        y += 3;
    }
}
