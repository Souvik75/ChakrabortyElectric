package com.chakraborty.electric;

import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.LinearLayout;

import java.util.List;

final class BillsPage implements Page {
    private String search = "";

    @Override
    public String title() {
        return "Bills";
    }

    @Override
    public void build(MainActivity app, LinearLayout content) {
        List<Bill> bills = app.db.bills();
        long due = 0;
        for (Bill b : bills) due += b.due();

        LinearLayout summary = Ui.card(app);
        summary.addView(Ui.text(app, "Total due from all customers", 14, Ui.DARK));
        summary.addView(Ui.bold(app, Money.rupees(due), 28, Ui.RED));
        content.addView(summary);
        content.addView(Ui.button(app, "+ New bill", () -> BillForm.edit(app, new Bill())));

        EditText box = Ui.input(app, content, "Search customer, phone or bill", search,
                InputType.TYPE_CLASS_TEXT);
        LinearLayout list = Ui.column(app);
        content.addView(list);
        show(app, list, bills);
        box.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}

            public void onTextChanged(CharSequence s, int a, int b, int c) {}

            public void afterTextChanged(Editable s) {
                search = s.toString();
                show(app, list, bills);
            }
        });
    }

    private void show(MainActivity app, LinearLayout list, List<Bill> bills) {
        list.removeAllViews();
        String q = search.trim().toLowerCase();
        for (Bill b : bills) {
            if (!(b.name + " " + b.customer + " " + b.phone).toLowerCase().contains(q)) continue;
            list.addView(card(app, b));
        }
        if (list.getChildCount() == 0) {
            list.addView(Ui.text(app, "No bills to show.", 16, Ui.DARK));
        }
    }

    static LinearLayout card(MainActivity app, Bill b) {
        LinearLayout card = Ui.card(app);
        card.addView(Ui.bold(app, b.name, 18, Ui.DARK));
        card.addView(Ui.text(app, b.customer + " · " + Ui.nice(b.date), 14, Ui.DARK));
        card.addView(Ui.text(app, "Total " + Money.rupees(b.total) + "   Your amount "
                + Money.rupees(b.yours) + "   Paid " + Money.rupees(b.paid()), 14, Ui.DARK));
        card.addView(Ui.bold(app, b.due() > 0 ? "Due " + Money.rupees(b.due()) : "Fully paid",
                17, b.due() > 0 ? Ui.RED : Ui.GREEN));
        card.setOnClickListener(v -> app.open(new BillPage(b.id)));
        return card;
    }
}
