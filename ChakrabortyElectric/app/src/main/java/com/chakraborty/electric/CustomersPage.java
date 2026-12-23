package com.chakraborty.electric;

import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Total due per customer, with one-tap reminder. */
final class CustomersPage implements Page {
    @Override
    public String title() {
        return "Customer dues";
    }

    @Override
    public void build(MainActivity app, LinearLayout content) {
        Map<String, List<Bill>> byCustomer = new LinkedHashMap<>();
        for (Bill b : app.db.bills()) {
            if (b.due() > 0) {
                byCustomer.computeIfAbsent(b.customerKey(), k -> new ArrayList<>()).add(b);
            }
        }
        if (byCustomer.isEmpty()) content.addView(Ui.text(app, "Nobody owes anything.", 16, Ui.DARK));
        for (Map.Entry<String, List<Bill>> e : byCustomer.entrySet()) {
            long due = 0;
            for (Bill b : e.getValue()) due += b.due();
            Bill first = e.getValue().get(0);
            LinearLayout card = Ui.card(app);
            card.addView(Ui.bold(app, first.customer, 18, Ui.DARK));
            card.addView(Ui.text(app, first.phone + "  (" + e.getValue().size() + " unpaid)", 14, Ui.DARK));
            card.addView(Ui.bold(app, "Due " + Money.rupees(due), 18, Ui.RED));
            card.addView(Ui.button(app, "Send due on WhatsApp (PDF)",
                    () -> Statement.send(app, e.getKey())));
            content.addView(card);
        }
    }
}
