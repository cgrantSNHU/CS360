// AccountsDatabase.java
/* SQLite helper for accounts.db. Creates accounts and checks logins. */
/*
Test User
    Username: test
    Password: test
 */

package com.conorgrant.inventorytrackingapp;

import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class AccountsDatabase extends SQLiteOpenHelper {

    private static final String DB_NAME = "accounts.db";
    private static final int VERSION = 1;
    private static final String TABLE = "users";

    public AccountsDatabase(Context context) {
        super(context, DB_NAME, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT UNIQUE NOT NULL, " +
                "password TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS" + TABLE);
        onCreate(db);
    }

    // CREATE: returns false if the username is already taken
    public boolean addUser(String username, String password) {
        ContentValues values = new ContentValues();
        values.put("username", username);
        values.put("password", password);
        return getWritableDatabase().insert(TABLE, null, values) != -1;
    }

    // READ: true if a row matches both username and password
    public boolean checkLogin(String username, String password) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id FROM " + TABLE + " WHERE username = ? AND password = ?",
                new String[]{username, password});
        boolean found = c.moveToFirst();
        c.close();
        return found;
    }
}
