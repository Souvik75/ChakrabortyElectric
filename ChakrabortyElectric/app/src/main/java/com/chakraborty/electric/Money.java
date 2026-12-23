package com.chakraborty.electric;

import java.math.BigDecimal;

/** Money is held as whole paise, so totals never drift. */
final class Money {
    private Money() {}

    /** "1,250.50" -> 125050. Throws IllegalArgumentException if not a valid amount. */
    static long parse(String text) {
        String t = text == null ? "" : text.replace(",", "").trim();
        if (!t.matches("\\d{1,10}(\\.\\d{0,2})?")) {
            throw new IllegalArgumentException("Enter a valid amount");
        }
        return new BigDecimal(t).movePointRight(2).longValueExact();
    }

    /** Plain number for edit boxes and CSV: 125050 -> "1250.50". */
    static String plain(long paise) {
        return BigDecimal.valueOf(paise, 2).toPlainString().replace(".00", "");
    }

    /** Indian grouping: 12345678900 -> "₹12,34,56,789". */
    static String rupees(long paise) {
        long abs = Math.abs(paise);
        String digits = Long.toString(abs / 100);
        StringBuilder out = new StringBuilder(digits);
        for (int i = digits.length() - 3; i > 0; i -= 2) out.insert(i, ',');
        long p = abs % 100;
        if (p != 0) out.append('.').append(p < 10 ? "0" : "").append(p);
        return (paise < 0 ? "-₹" : "₹") + out;
    }

    /** Number in the form WhatsApp expects. A 10-digit number is treated as Indian. */
    static String waNumber(String phone) {
        String d = phone == null ? "" : phone.replaceAll("\\D", "");
        if (d.length() == 11 && d.startsWith("0")) d = d.substring(1);
        return d.length() == 10 ? "91" + d : d;
    }
}
