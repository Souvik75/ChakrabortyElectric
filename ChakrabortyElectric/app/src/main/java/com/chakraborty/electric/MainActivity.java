package com.chakraborty.electric;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;

public class MainActivity extends Activity {
    static final int SAVE_BACKUP = 1, OPEN_BACKUP = 2;

    Db db;
    private final Deque<Page> stack = new ArrayDeque<>();
    private LinearLayout content;
    private TextView title;

    /** The menu. Add future pages here. */
    private Page[] menu() {
        return new Page[]{
                new BillsPage(),
                new CustomersPage(),
                new ComingSoonPage("Product items"),
                new ComingSoonPage("Costs"),
                new ComingSoonPage("Updates"),
                new BackupPage(),
        };
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        db = new Db(this);

        LinearLayout root = Ui.column(this);
        root.setBackgroundColor(Ui.BLUE);
        root.setFitsSystemWindows(true);

        LinearLayout bar = new LinearLayout(this);
        Button menuButton = Ui.button(this, "☰ Menu", this::showMenu);
        title = Ui.bold(this, "", 20, Color.WHITE);
        title.setPadding(Ui.dp(this, 12), Ui.dp(this, 14), 0, Ui.dp(this, 14));
        bar.addView(menuButton);
        bar.addView(title);
        root.addView(bar);

        content = Ui.column(this);
        int pad = Ui.dp(this, 12);
        content.setPadding(pad, pad, pad, pad);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.rgb(240, 242, 245));
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(root);
        open(new BillsPage());
    }

    private void showMenu() {
        Page[] pages = menu();
        String[] names = new String[pages.length];
        for (int i = 0; i < pages.length; i++) names[i] = pages[i].title();
        new AlertDialog.Builder(this).setTitle("ChakrabortyElectric")
                .setItems(names, (d, i) -> {
                    stack.clear();
                    if (i != 0) stack.push(new BillsPage()); // Back returns to Bills
                    open(pages[i]);
                }).show();
    }

    void open(Page p) {
        stack.push(p);
        refresh();
    }

    void back() {
        if (stack.size() > 1) {
            stack.pop();
            refresh();
        } else {
            finish();
        }
    }

    void refresh() {
        Page p = stack.peek();
        title.setText(p.title());
        content.removeAllViews();
        p.build(this, content);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        back();
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        if (result != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (request == SAVE_BACKUP) {
            try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                out.write(db.backupJson().getBytes(StandardCharsets.UTF_8));
                Ui.toast(this, "Backup saved");
            } catch (Exception e) {
                Ui.toast(this, "Backup failed: " + e.getMessage());
            }
        } else if (request == OPEN_BACKUP) {
            Ui.confirm(this, "Replace ALL current bills with this backup?", () -> {
                try (InputStream in = getContentResolver().openInputStream(uri)) {
                    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                    byte[] buf = new byte[8192];
                    for (int n; (n = in.read(buf)) > 0; ) bytes.write(buf, 0, n);
                    db.restoreJson(new String(bytes.toByteArray(), StandardCharsets.UTF_8));
                    Ui.toast(this, "Backup restored");
                    refresh();
                } catch (Exception e) {
                    Ui.toast(this, "Restore failed: " + e.getMessage());
                }
            });
        }
    }
}
