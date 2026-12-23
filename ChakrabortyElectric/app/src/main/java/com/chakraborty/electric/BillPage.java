package com.chakraborty.electric;

import android.widget.LinearLayout;

/** One bill: details, dated payments, remaining due. */
final class BillPage implements Page {
    private final long id;

    BillPage(long id) {
        this.id = id;
    }

    @Override
    public String title() {
        return "Bill details";
    }

    @Override
    public void build(MainActivity app, LinearLayout content) {
        Bill b = app.db.bill(id);
        if (b == null) return;

        LinearLayout info = Ui.card(app);
        info.addView(Ui.bold(app, b.name, 20, Ui.DARK));
        info.addView(Ui.text(app, b.customer + (b.phone.isEmpty() ? "" : " · " + b.phone), 16, Ui.DARK));
        info.addView(Ui.text(app, "Bill date: " + Ui.nice(b.date), 15, Ui.DARK));
        info.addView(Ui.text(app, "Total amount: " + Money.rupees(b.total), 15, Ui.DARK));
        info.addView(Ui.text(app, "Your amount: " + Money.rupees(b.yours), 15, Ui.DARK));
        if (!b.note.isEmpty()) info.addView(Ui.text(app, b.note, 14, Ui.DARK));
        info.addView(Ui.bold(app, "Remaining due: " + Money.rupees(b.due()), 20,
                b.due() > 0 ? Ui.RED : Ui.GREEN));
        content.addView(info);

        LinearLayout pays = Ui.card(app);
        pays.addView(Ui.bold(app, "Payments (tap to change)", 16, Ui.DARK));
        if (b.payments.isEmpty()) pays.addView(Ui.text(app, "None yet", 15, Ui.DARK));
        for (Bill.Payment p : b.payments) {
            android.widget.TextView row = Ui.text(app,
                    Ui.nice(p.date) + "  —  " + Money.rupees(p.amount), 17, Ui.BLUE);
            row.setPadding(0, Ui.dp(app, 10), 0, Ui.dp(app, 10));
            row.setOnClickListener(v -> BillForm.payment(app, b, p));
            pays.addView(row);
        }
        content.addView(pays);

        if (b.due() > 0) {
            content.addView(Ui.button(app, "+ Add payment",
                    () -> BillForm.payment(app, b, new Bill.Payment())));
        }
        content.addView(Ui.button(app, "Send due on WhatsApp (PDF)",
                () -> Statement.send(app, b.customerKey())));
        content.addView(Ui.button(app, "Edit bill", () -> BillForm.edit(app, b)));
        content.addView(Ui.button(app, "Delete bill",
                () -> Ui.confirm(app, "Delete this bill and its payments?", () -> {
                    app.db.deleteBill(b.id);
                    app.back();
                })));
    }
}
