package com.example.individual_assigment_wafiuddeen;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class BillDetailsActivity extends AppCompatActivity {

    private TextView tvDetailMonth;
    private TextView tvDetailUnits;
    private TextView tvDetailCharges;
    private TextView tvDetailRebate;
    private TextView tvDetailFinalCost;

    private Button btnEditBill;
    private Button btnDeleteBill;
    private Button btnBackDetails;

    private DBHelper dbHelper;
    private int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_details);

        tvDetailMonth = findViewById(R.id.tvDetailMonth);
        tvDetailUnits = findViewById(R.id.tvDetailUnits);
        tvDetailCharges = findViewById(R.id.tvDetailCharges);
        tvDetailRebate = findViewById(R.id.tvDetailRebate);
        tvDetailFinalCost = findViewById(R.id.tvDetailFinalCost);

        btnEditBill = findViewById(R.id.btnEditBill);
        btnDeleteBill = findViewById(R.id.btnDeleteBill);
        btnBackDetails = findViewById(R.id.btnBackDetails);

        dbHelper = new DBHelper(this);

        billId = getIntent().getIntExtra("bill_id", -1);

        btnBackDetails.setOnClickListener(v -> finish());

        // Open Edit Bill page
        btnEditBill.setOnClickListener(v -> {
            Intent intent = new Intent(
                    BillDetailsActivity.this,
                    EditBillActivity.class
            );

            intent.putExtra("bill_id", billId);
            startActivity(intent);
        });

        btnDeleteBill.setOnClickListener(v -> confirmDelete());

        loadBillDetails();
    }

    private void loadBillDetails() {

        if (billId == -1) {
            Toast.makeText(this,
                    "Bill not found.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Cursor cursor = dbHelper.getBillById(billId);

        if (cursor != null) {

            if (cursor.moveToFirst()) {

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow("month"));

                int units = cursor.getInt(
                        cursor.getColumnIndexOrThrow("units"));

                double totalCharges = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("total_charges"));

                int rebate = cursor.getInt(
                        cursor.getColumnIndexOrThrow("rebate_percentage"));

                double finalCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("final_cost"));

                tvDetailMonth.setText("Month: " + month);
                tvDetailUnits.setText("Units: " + units + " kWh");

                tvDetailCharges.setText(String.format(
                        Locale.US,
                        "Total Charges: RM %.2f",
                        totalCharges
                ));

                tvDetailRebate.setText("Rebate: " + rebate + "%");

                tvDetailFinalCost.setText(String.format(
                        Locale.US,
                        "Final Cost: RM %.2f",
                        finalCost
                ));

            } else {
                Toast.makeText(this,
                        "Bill record not found.",
                        Toast.LENGTH_SHORT).show();
                finish();
            }

            cursor.close();
        }
    }

    private void confirmDelete() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete this bill?")
                .setPositiveButton("Yes", (dialog, which) -> {

                    int result = dbHelper.deleteBill(billId);

                    if (result > 0) {
                        Toast.makeText(this,
                                "Bill deleted successfully.",
                                Toast.LENGTH_SHORT).show();

                        finish();
                    } else {
                        Toast.makeText(this,
                                "Unable to delete bill.",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Refresh details after editing
    @Override
    protected void onResume() {
        super.onResume();
        loadBillDetails();
    }
}
