package com.zhuna.worthit;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class DBHelper extends SQLiteOpenHelper {
    private static final int VERSION = 1;
    private static final String DB_NAME = "worthit.db";
    public static final String TB_WISHLIST = "tb_wishlist";
    public static final String TB_ASSETS = "tb_assets";


    public DBHelper(@Nullable Context context, @Nullable String name,
                    @Nullable SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version);
    }

    public DBHelper(@Nullable Context context) {
        super(context, DB_NAME, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TB_WISHLIST + " (" +
                "ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "NAME TEXT, " +
                "PRICE REAL, " +
                "CATEGORY TEXT, " +
                "NOTE TEXT, " +
                "EXPECTED_DAYS INTEGER, " +
                "COOLDOWN_HOURS INTEGER, " +
                "CREATED_AT INTEGER, " +
                "STATUS INTEGER, " +
                "DECIDED_AT INTEGER)");

        db.execSQL("CREATE TABLE " + TB_ASSETS + " (" +
                "ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "NAME TEXT, " +
                "PRICE REAL, " +
                "CATEGORY TEXT, " +
                "BILLING_MODE INTEGER, " +
                "PURCHASE_DATE INTEGER, " +
                "USE_COUNT INTEGER, " +
                "CYCLE_DAYS INTEGER, " +
                "NOTE TEXT, " +
                "STATUS INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

    }
}
