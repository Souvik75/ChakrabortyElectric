package com.chakraborty.electric;

import android.widget.LinearLayout;

/** Placeholder for a future page. Replace with a real Page when ready. */
final class ComingSoonPage implements Page {
    private final String name;

    ComingSoonPage(String name) {
        this.name = name;
    }

    @Override
    public String title() {
        return name;
    }

    @Override
    public void build(MainActivity app, LinearLayout content) {
        content.addView(Ui.text(app, name + " will be added in a later version.", 16, Ui.DARK));
    }
}
