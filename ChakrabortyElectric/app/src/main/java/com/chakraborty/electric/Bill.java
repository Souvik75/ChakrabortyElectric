package com.chakraborty.electric;

import java.util.ArrayList;
import java.util.List;

final class Bill {
    long id;
    String customer = "", phone = "", name = "", date = "", note = "";
    long total;   // full bill value
    long yours;   // amount this customer has to pay
    final List<Payment> payments = new ArrayList<>();

    static final class Payment {
        long id, amount;
        String date = "";
    }

    long paid() {
        long sum = 0;
        for (Payment p : payments) sum += p.amount;
        return sum;
    }

    long due() {
        return yours - paid();
    }

    /** Bills with the same key belong to the same customer. */
    String customerKey() {
        String n = Money.waNumber(phone);
        return n.isEmpty() ? "name:" + customer.trim().toLowerCase() : n + "|" + customer.trim().toLowerCase();
    }
}
