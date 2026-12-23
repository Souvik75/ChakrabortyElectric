package com.chakraborty.electric;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** All storage. New pages (products, costs...) add their tables in onUpgrade. */
final class Db extends SQLiteOpenHelper {
    Db(Context c) {
        super(c, "electric.db", null, 1);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE bills(id INTEGER PRIMARY KEY AUTOINCREMENT, customer TEXT NOT NULL,"
                + " phone TEXT, name TEXT NOT NULL, date TEXT, note TEXT, total INTEGER, yours INTEGER)");
        db.execSQL("CREATE TABLE payments(id INTEGER PRIMARY KEY AUTOINCREMENT, bill_id INTEGER NOT NULL"
                + " REFERENCES bills(id) ON DELETE CASCADE, date TEXT, amount INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Add new tables here when the version goes up. Never drop bills or payments.
    }

    List<Bill> bills() {
        Map<Long, Bill> map = new LinkedHashMap<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT id,customer,phone,name,date,note,total,yours FROM bills"
                + " ORDER BY date DESC, id DESC", null)) {
            while (c.moveToNext()) {
                Bill b = new Bill();
                b.id = c.getLong(0);
                b.customer = c.getString(1);
                b.phone = c.getString(2);
                b.name = c.getString(3);
                b.date = c.getString(4);
                b.note = c.getString(5);
                b.total = c.getLong(6);
                b.yours = c.getLong(7);
                map.put(b.id, b);
            }
        }
        try (Cursor c = db.rawQuery("SELECT id,bill_id,date,amount FROM payments ORDER BY date, id", null)) {
            while (c.moveToNext()) {
                Bill b = map.get(c.getLong(1));
                if (b == null) continue;
                Bill.Payment p = new Bill.Payment();
                p.id = c.getLong(0);
                p.date = c.getString(2);
                p.amount = c.getLong(3);
                b.payments.add(p);
            }
        }
        return new ArrayList<>(map.values());
    }

    Bill bill(long id) {
        for (Bill b : bills()) if (b.id == id) return b;
        return null;
    }

    void save(Bill b) {
        ContentValues v = new ContentValues();
        v.put("customer", b.customer);
        v.put("phone", b.phone);
        v.put("name", b.name);
        v.put("date", b.date);
        v.put("note", b.note);
        v.put("total", b.total);
        v.put("yours", b.yours);
        if (b.id == 0) b.id = getWritableDatabase().insertOrThrow("bills", null, v);
        else getWritableDatabase().update("bills", v, "id=?", new String[]{"" + b.id});
    }

    void savePayment(long billId, Bill.Payment p) {
        ContentValues v = new ContentValues();
        v.put("bill_id", billId);
        v.put("date", p.date);
        v.put("amount", p.amount);
        if (p.id == 0) p.id = getWritableDatabase().insertOrThrow("payments", null, v);
        else getWritableDatabase().update("payments", v, "id=?", new String[]{"" + p.id});
    }

    void deleteBill(long id) {
        getWritableDatabase().delete("bills", "id=?", new String[]{"" + id});
    }

    void deletePayment(long id) {
        getWritableDatabase().delete("payments", "id=?", new String[]{"" + id});
    }

    String backupJson() throws JSONException {
        JSONArray all = new JSONArray();
        for (Bill b : bills()) {
            JSONArray pays = new JSONArray();
            for (Bill.Payment p : b.payments) {
                pays.put(new JSONObject().put("date", p.date).put("amount", p.amount));
            }
            all.put(new JSONObject().put("customer", b.customer).put("phone", b.phone)
                    .put("name", b.name).put("date", b.date).put("note", b.note)
                    .put("total", b.total).put("yours", b.yours).put("payments", pays));
        }
        return new JSONObject().put("app", "ChakrabortyElectric").put("bills", all).toString(2);
    }

    /** Replaces all data. If the file is bad, nothing changes. */
    void restoreJson(String json) throws JSONException {
        JSONObject root = new JSONObject(json);
        if (!"ChakrabortyElectric".equals(root.optString("app"))) {
            throw new JSONException("Not a ChakrabortyElectric backup");
        }
        JSONArray all = root.getJSONArray("bills");
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("payments", null, null);
            db.delete("bills", null, null);
            for (int i = 0; i < all.length(); i++) {
                JSONObject o = all.getJSONObject(i);
                Bill b = new Bill();
                b.customer = o.getString("customer");
                b.phone = o.optString("phone");
                b.name = o.getString("name");
                b.date = o.optString("date");
                b.note = o.optString("note");
                b.total = o.getLong("total");
                b.yours = o.getLong("yours");
                save(b);
                JSONArray pays = o.getJSONArray("payments");
                for (int j = 0; j < pays.length(); j++) {
                    Bill.Payment p = new Bill.Payment();
                    p.date = pays.getJSONObject(j).getString("date");
                    p.amount = pays.getJSONObject(j).getLong("amount");
                    savePayment(b.id, p);
                }
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }
}
