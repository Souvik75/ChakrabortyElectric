package com.chakraborty.electric;

import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;

/** Forms for adding and editing bills and payments. */
final class BillForm {
    private BillForm() {}

    static void edit(MainActivity app, Bill b) {
        boolean fresh = b.id == 0;
        LinearLayout f = Ui.column(app);
        EditText customer = Ui.input(app, f, "Customer name", b.customer, Ui.WORDS);
        EditText phone = Ui.input(app, f, "WhatsApp number", b.phone, InputType.TYPE_CLASS_PHONE);
        EditText name = Ui.input(app, f, "Bill name", b.name, Ui.WORDS);
        EditText total = Ui.input(app, f, "Total amount", fresh ? "" : Money.plain(b.total), Ui.DECIMAL);
        EditText yours = Ui.input(app, f, "Your amount (blank = total)",
                fresh ? "" : Money.plain(b.yours), Ui.DECIMAL);
        Button date = Ui.dateButton(app, "Bill date", b.date);
        f.addView(date);
        EditText note = Ui.input(app, f, "Other details", b.note, InputType.TYPE_CLASS_TEXT);

        Ui.form(app, fresh ? "New bill" : "Edit bill", f, () -> {
            String c = customer.getText().toString().trim();
            String n = name.getText().toString().trim();
            if (c.isEmpty() || n.isEmpty()) {
                throw new IllegalArgumentException("Enter customer name and bill name");
            }
            long t = Money.parse(total.getText().toString());
            String y = yours.getText().toString().trim();
            long mine = y.isEmpty() ? t : Money.parse(y);
            if (mine < b.paid()) {
                throw new IllegalArgumentException("Your amount is less than what is already paid");
            }
            b.customer = c;
            b.phone = phone.getText().toString().trim();
            b.name = n;
            b.total = t;
            b.yours = mine;
            b.date = (String) date.getTag();
            b.note = note.getText().toString().trim();
            app.db.save(b);
            if (fresh) app.open(new BillPage(b.id));
            else app.refresh();
        });
    }

    static void payment(MainActivity app, Bill b, Bill.Payment p) {
        boolean fresh = p.id == 0;
        long allowed = b.due() + p.amount;
        LinearLayout f = Ui.column(app);
        f.addView(Ui.text(app, "Up to " + Money.rupees(allowed), 14, Ui.DARK));
        EditText amount = Ui.input(app, f, "Amount paid", fresh ? "" : Money.plain(p.amount), Ui.DECIMAL);
        Button date = Ui.dateButton(app, "Paid date", p.date);
        f.addView(date);
        if (!fresh) {
            f.addView(Ui.text(app, "To remove a wrong entry, save the amount as 0.", 13, Ui.DARK));
        }

        Ui.form(app, fresh ? "Add payment" : "Edit payment", f, () -> {
            long value = Money.parse(amount.getText().toString());
            if (value > allowed) throw new IllegalArgumentException("That is more than the due amount");
            if (value == 0) {
                if (fresh) throw new IllegalArgumentException("Enter an amount above 0");
                app.db.deletePayment(p.id);
            } else {
                p.amount = value;
                p.date = (String) date.getTag();
                app.db.savePayment(b.id, p);
            }
            app.refresh();
        });
    }
}
