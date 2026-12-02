package com.example.individual_assigment_wafiuddeen;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "WattWise.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_BILLS = "bills";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_BILLS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month TEXT, " +
                "units INTEGER, " +
                "total_charges REAL, " +
                "rebate_percentage INTEGER, " +
                "final_cost REAL)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    // Save a new bill
    public long insertBill(String month, int units,
                           double totalCharges,
                           int rebatePercentage,
                           double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("month", month);
        values.put("units", units);
        values.put("total_charges", totalCharges);
        values.put("rebate_percentage", rebatePercentage);
        values.put("final_cost", finalCost);

        return db.insert(TABLE_BILLS, null, values);
    }

    // Retrieve all bills
    public Cursor getAllBills() {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TABLE_BILLS + " ORDER BY id DESC",
                null
        );
    }

    // Retrieve one bill using its ID
    public Cursor getBillById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TABLE_BILLS + " WHERE id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // Update an existing bill
    public int updateBill(int id, String month, int units,
                          double totalCharges,
                          int rebatePercentage,
                          double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("month", month);
        values.put("units", units);
        values.put("total_charges", totalCharges);
        values.put("rebate_percentage", rebatePercentage);
        values.put("final_cost", finalCost);

        return db.update(
                TABLE_BILLS,
                values,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // Delete a bill
    public int deleteBill(int id) {
        SQLiteDatabase db = this.getWritableDatabase();

        return db.delete(
                TABLE_BILLS,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }
}
