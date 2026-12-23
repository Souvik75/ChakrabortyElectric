package com.chakraborty.electric;

import android.widget.LinearLayout;

/** One screen. To add a menu page, implement this and list it in MainActivity.menu(). */
interface Page {
    String title();

    /** Fill the screen. Called again each time the page is refreshed. */
    void build(MainActivity app, LinearLayout content);
}
