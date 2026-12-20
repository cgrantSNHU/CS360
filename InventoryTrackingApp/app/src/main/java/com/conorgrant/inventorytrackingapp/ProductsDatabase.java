// ProductsDatabase.java
/* SQLite helper for products.db. Provides create, read, update, and delete for inventory items. */

package com.conorgrant.inventorytrackingapp;

import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class ProductsDatabase extends SQLiteOpenHelper {
    private static final String DB_NAME = "products.db";
    private static final int VERSION = 1;
    private static final String TABLE = "products";

    public ProductsDatabase(Context context) {
        super(context, DB_NAME, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "description TEXT, " +
                "quantity INTEGER NOT NULL DEFAULT 0)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    // CREATE
    public boolean addItem(String name, String description, int quantity) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("description", description);
        values.put("quantity", quantity);
        return getWritableDatabase().insert(TABLE, null, values) != -1;
    }

    // READ
    public List<Item> getAllItems() {
        List<Item> items = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, name, description, quantity " +
                        "FROM " + TABLE + " ORDER BY name", null
        );
        while (c.moveToNext()) {
            items.add(new Item(c.getLong(0), c.getString(1), c.getString(2), c.getInt(3)));
        }
        c.close();
        return items;
    }

    // UPDATE
    public void adjustQuantity(long id, int delta) {
        getWritableDatabase().execSQL(
                "UPDATE " + TABLE + " SET quantity = MAX(0, quantity + ?) WHERE id = ?",
                new Object[]{delta, id});
    }

    // DELETE
    public boolean deleteItem(long id) {
        int rows = getWritableDatabase().delete(
                TABLE, "id = ?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    // Read item quantity for SMS alerts
    public Item getItem(long id) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, name, description, quantity FROM " + TABLE + " WHERE id = ?",
                new String[]{String.valueOf(id)});
        Item item = null;
        if (c.moveToFirst()) {
            item = new Item(c.getLong(0), c.getString(1), c.getString(2), c.getInt(3));
        }
        c.close();
        return item;
    }

}
