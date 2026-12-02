package com.example.individual_assigment_wafiuddeen;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private ListView listViewBills;
    private Button btnBack;
    private DBHelper dbHelper;

    private ArrayList<Integer> billIds;
    private ArrayList<String> billList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listViewBills = findViewById(R.id.listViewBills);
        btnBack = findViewById(R.id.btnBack);

        dbHelper = new DBHelper(this);

        btnBack.setOnClickListener(v -> finish());

        loadBillHistory();

        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            int selectedBillId = billIds.get(position);

            Intent intent = new Intent(
                    HistoryActivity.this,
                    BillDetailsActivity.class
            );

            intent.putExtra("bill_id", selectedBillId);
            startActivity(intent);
        });
    }

    private void loadBillHistory() {

        billList = new ArrayList<>();
        billIds = new ArrayList<>();

        Cursor cursor = dbHelper.getAllBills();

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    int billId = cursor.getInt(
                            cursor.getColumnIndexOrThrow("id")
                    );

                    String month = cursor.getString(
                            cursor.getColumnIndexOrThrow("month")
                    );

                    double finalCost = cursor.getDouble(
                            cursor.getColumnIndexOrThrow("final_cost")
                    );

                    billIds.add(billId);

                    String record = String.format(
                            Locale.US,
                            "%s     |     RM %.2f",
                            month,
                            finalCost
                    );

                    billList.add(record);

                } while (cursor.moveToNext());
            }

            cursor.close();
        }

        if (billList.isEmpty()) {
            Toast.makeText(
                    this,
                    "No saved bills found.",
                    Toast.LENGTH_SHORT
            ).show();
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                billList
        );

        listViewBills.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (dbHelper != null && listViewBills != null) {
            loadBillHistory();
        }
    }
}
