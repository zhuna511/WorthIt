package com.zhuna.worthit;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

public class WishlistManager {
    private DBHelper dbHelper;
    private String TBNAME;

    public WishlistManager(Context context) {
        dbHelper = new DBHelper(context);
        TBNAME = DBHelper.TB_WISHLIST;
    }

    // 新增一条想买记录
    public void add(WishlistItem item) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = itemToValues(item);
        db.insert(TBNAME, null, values);
        db.close();
    }

    // 修改想买记录
    public void update(WishlistItem item) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = itemToValues(item);
        db.update(TBNAME, values, "ID=?", new String[]{String.valueOf(item.getId())});
        db.close();
    }

    // 删除单条记录
    public void delete(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(TBNAME, "ID=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // 清空整张表
    public void deleteAll() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(TBNAME, null, null);
        db.close();
    }

    // 按状态查询
    public List<WishlistItem> listByStatus(int status) {
        List<WishlistItem> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                TBNAME,
                null,
                "STATUS=?",
                new String[]{String.valueOf(status)},
                null,
                null,
                "CREATED_AT DESC"
        );
        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(cursorToItem(cursor));
            }
            cursor.close();
        }
        db.close();
        return list;
    }

    // 查询全部记录
    public List<WishlistItem> listAll() {
        List<WishlistItem> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(TBNAME, null, null, null, null, null, "CREATED_AT DESC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(cursorToItem(cursor));
            }
            cursor.close();
        }
        db.close();
        return list;
    }

    // 按 ID 查单条记录
    public WishlistItem findById(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                TBNAME,
                null,
                "ID=?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );
        WishlistItem item = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                item = cursorToItem(cursor);
            }
            cursor.close();
        }
        db.close();
        return item;
    }

    // 点击“拔草省钱”：标记为已拔草，并记下做决定的时间
    public void markAsSaved(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("STATUS", WishlistItem.STATUS_SAVED);
        values.put("DECIDED_AT", System.currentTimeMillis());
        db.update(TBNAME, values, "ID=?", new String[]{String.valueOf(id)});
        db.close();
    }


    // 点击“已入手”：标记为已买入，并记下做决定的时间
    public void markAsBought(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("STATUS", WishlistItem.STATUS_BOUGHT);
        values.put("DECIDED_AT", System.currentTimeMillis());
        db.update(TBNAME, values, "ID=?", new String[]{String.valueOf(id)});
        db.close();
    }


    // 统计一共“拔草省下”了多少钱
    public double getTotalSavedAmount() {
        double total = 0.0;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT SUM(PRICE) FROM " + TBNAME + " WHERE STATUS=?",
                new String[]{String.valueOf(WishlistItem.STATUS_SAVED)}
        );
        if (cursor != null) {
            if (cursor.moveToFirst() && !cursor.isNull(0)) {
                total = cursor.getDouble(0);
            }
            cursor.close();
        }
        db.close();
        return total;
    }


    // 统计一共拔草了几件
    public int getSavedCount() {
        int count = 0;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TBNAME + " WHERE STATUS=?",
                new String[]{String.valueOf(WishlistItem.STATUS_SAVED)}
        );
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        }
        db.close();
        return count;
    }


    // 把对象打包成ContentValues
    private ContentValues itemToValues(WishlistItem item) {
        ContentValues values = new ContentValues();
        values.put("NAME", item.getName());
        values.put("PRICE", item.getPrice());
        values.put("CATEGORY", item.getCategory());
        values.put("NOTE", item.getNote());
        values.put("EXPECTED_DAYS", item.getExpectedDays());
        values.put("COOLDOWN_HOURS", item.getCooldownHours());
        values.put("CREATED_AT", item.getCreatedAt());
        values.put("STATUS", item.getStatus());
        values.put("DECIDED_AT", item.getDecidedAt());
        return values;
    }


    // 把Cursor转成WishlistItem对象
    private WishlistItem cursorToItem(Cursor cursor) {
        WishlistItem item = new WishlistItem();
        item.setId(cursor.getInt(cursor.getColumnIndexOrThrow("ID")));
        item.setName(cursor.getString(cursor.getColumnIndexOrThrow("NAME")));
        item.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow("PRICE")));
        item.setCategory(cursor.getString(cursor.getColumnIndexOrThrow("CATEGORY")));
        item.setNote(cursor.getString(cursor.getColumnIndexOrThrow("NOTE")));
        item.setExpectedDays(cursor.getInt(cursor.getColumnIndexOrThrow("EXPECTED_DAYS")));
        item.setCooldownHours(cursor.getInt(cursor.getColumnIndexOrThrow("COOLDOWN_HOURS")));
        item.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow("CREATED_AT")));
        item.setStatus(cursor.getInt(cursor.getColumnIndexOrThrow("STATUS")));
        item.setDecidedAt(cursor.getLong(cursor.getColumnIndexOrThrow("DECIDED_AT")));
        return item;
    }
}
