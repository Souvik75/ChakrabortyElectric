package com.chakraborty.electric;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Small helpers so screens stay short. */
final class Ui {
    private Ui() {}

    static final int BLUE = Color.rgb(13, 71, 161);
    static final int RED = Color.rgb(183, 28, 28);
    static final int GREEN = Color.rgb(27, 94, 32);
    static final int DARK = Color.rgb(33, 33, 33);

    static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    static LinearLayout column(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    static TextView text(Context c, String s, int sp, int color) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setPadding(0, dp(c, 3), 0, dp(c, 3));
        return t;
    }

    static TextView bold(Context c, String s, int sp, int color) {
        TextView t = text(c, s, sp, color);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    static Button button(Context c, String label, Runnable action) {
        Button b = new Button(c);
        b.setText(label);
        b.setAllCaps(false);
        b.setOnClickListener(v -> action.run());
        return b;
    }

    static LinearLayout card(Context c) {
        LinearLayout l = column(c);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.WHITE);
        bg.setCornerRadius(dp(c, 10));
        l.setBackground(bg);
        l.setPadding(dp(c, 14), dp(c, 10), dp(c, 14), dp(c, 10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 0, 0, dp(c, 10));
        l.setLayoutParams(lp);
        return l;
    }

    static EditText input(Context c, LinearLayout parent, String hint, String value, int type) {
        EditText e = new EditText(c);
        e.setHint(hint);
        e.setInputType(type);
        e.setText(value);
        parent.addView(e);
        return e;
    }

    static final int WORDS = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS;
    static final int DECIMAL = InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL;

    static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    /** "2026-12-23" -> "23 Dec 2026". */
    static String nice(String iso) {
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso);
            return new SimpleDateFormat("dd MMM yyyy", Locale.US).format(d);
        } catch (ParseException e) {
            return iso;
        }
    }

    /** A button that shows a date and opens a calendar. Read the value with getTag(). */
    static Button dateButton(Context c, String label, String iso) {
        Button b = new Button(c);
        b.setAllCaps(false);
        String start = iso == null || iso.isEmpty() ? today() : iso;
        b.setTag(start);
        b.setText(label + ": " + nice(start));
        b.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            try {
                cal.setTime(new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse((String) b.getTag()));
            } catch (ParseException ignored) {
                // keep today
            }
            new DatePickerDialog(c, (view, y, m, d) -> {
                String picked = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d);
                b.setTag(picked);
                b.setText(label + ": " + nice(picked));
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });
        return b;
    }

    interface Save {
        /** Throw IllegalArgumentException to show a message and keep the form open. */
        void run();
    }

    static void form(Context c, String title, LinearLayout body, Save save) {
        int pad = dp(c, 20);
        body.setPadding(pad, dp(c, 8), pad, 0);
        android.widget.ScrollView scroll = new android.widget.ScrollView(c);
        scroll.addView(body);
        AlertDialog d = new AlertDialog.Builder(c).setTitle(title).setView(scroll)
                .setPositiveButton("Save", null).setNegativeButton("Cancel", null).create();
        d.show();
        d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            try {
                save.run();
                d.dismiss();
            } catch (IllegalArgumentException e) {
                toast(c, e.getMessage());
            }
        });
    }

    static void confirm(Context c, String message, Runnable yes) {
        new AlertDialog.Builder(c).setMessage(message)
                .setPositiveButton("Yes", (d, w) -> yes.run())
                .setNegativeButton("No", null).show();
    }

    static void toast(Context c, String s) {
        Toast.makeText(c, s, Toast.LENGTH_LONG).show();
    }
}
