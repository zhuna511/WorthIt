package com.zhuna.worthit;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

public class AssetManager {
    private DBHelper dbHelper;
    private String TBNAME;

    public AssetManager(Context context) {
        dbHelper = new DBHelper(context);
        TBNAME = DBHelper.TB_ASSETS;
    }


    // 新增一条资产
    public void add(AssetItem item) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = itemToValues(item);
        db.insert(TBNAME, null, values);
        db.close();
    }

    // 修改资产信息
    public void update(AssetItem item) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = itemToValues(item);
        db.update(TBNAME, values, "ID=?", new String[]{String.valueOf(item.getId())});
        db.close();
    }

    // 删除单条资产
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

    // 查询全部资产
    public List<AssetItem> listAll() {
        List<AssetItem> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(TBNAME, null, null, null, null, null, "PURCHASE_DATE DESC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(cursorToItem(cursor));
            }
            cursor.close();
        }
        db.close();
        return list;
    }

    // 按状态查询
    public List<AssetItem> listByStatus(int status) {
        List<AssetItem> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                TBNAME,
                null,
                "STATUS=?",
                new String[]{String.valueOf(status)},
                null,
                null,
                "PURCHASE_DATE DESC"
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

    // 筛选“还在用”的资产
    public List<AssetItem> listFiltered(String category, String keyword) {
        List<AssetItem> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        StringBuilder selection = new StringBuilder("STATUS=?");
        List<String> args = new ArrayList<>();
        args.add(String.valueOf(AssetItem.STATUS_ACTIVE));

        if (category != null && !category.isEmpty() && !"全部".equals(category)) {
            selection.append(" AND CATEGORY=?");
            args.add(category);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            selection.append(" AND NAME LIKE ?");
            args.add("%" + keyword.trim() + "%");
        }

        Cursor cursor = db.query(
                TBNAME,
                null,
                selection.toString(),
                args.toArray(new String[0]),
                null,
                null,
                "PURCHASE_DATE DESC"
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

    // 按 ID 查单条资产
    public AssetItem findById(int id) {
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
        AssetItem item = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                item = cursorToItem(cursor);
            }
            cursor.close();
        }
        db.close();
        return item;
    }

    // 按次打卡
    public void incrementUseCount(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL("UPDATE " + TBNAME + " SET USE_COUNT = USE_COUNT + 1 WHERE ID = ?",
                new Object[]{id});
        db.close();
    }

    // 修改资产状态
    public void updateStatus(int id, int status) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("STATUS", status);
        db.update(TBNAME, values, "ID=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // 统计所有“还在用”资产的总花费
    public double getTotalActivePrice() {
        double total = 0.0;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT SUM(PRICE) FROM " + TBNAME + " WHERE STATUS=?",
                new String[]{String.valueOf(AssetItem.STATUS_ACTIVE)}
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

    // 把对象打包成ContentValues
    private ContentValues itemToValues(AssetItem item) {
        ContentValues values = new ContentValues();
        values.put("NAME", item.getName());
        values.put("PRICE", item.getPrice());
        values.put("CATEGORY", item.getCategory());
        values.put("BILLING_MODE", item.getBillingMode());
        values.put("PURCHASE_DATE", item.getPurchaseDate());
        values.put("USE_COUNT", item.getUseCount());
        values.put("CYCLE_DAYS", item.getCycleDays());
        values.put("NOTE", item.getNote());
        values.put("STATUS", item.getStatus());
        return values;
    }


    // 把Cursor当前行转成AssetItem对象
    private AssetItem cursorToItem(Cursor cursor) {
        AssetItem item = new AssetItem();
        item.setId(cursor.getInt(cursor.getColumnIndexOrThrow("ID")));
        item.setName(cursor.getString(cursor.getColumnIndexOrThrow("NAME")));
        item.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow("PRICE")));
        item.setCategory(cursor.getString(cursor.getColumnIndexOrThrow("CATEGORY")));
        item.setBillingMode(cursor.getInt(cursor.getColumnIndexOrThrow("BILLING_MODE")));
        item.setPurchaseDate(cursor.getLong(cursor.getColumnIndexOrThrow("PURCHASE_DATE")));
        item.setUseCount(cursor.getInt(cursor.getColumnIndexOrThrow("USE_COUNT")));
        item.setCycleDays(cursor.getInt(cursor.getColumnIndexOrThrow("CYCLE_DAYS")));
        item.setNote(cursor.getString(cursor.getColumnIndexOrThrow("NOTE")));
        item.setStatus(cursor.getInt(cursor.getColumnIndexOrThrow("STATUS")));
        return item;
    }
}
