package com.example.individual_assigment_wafiuddeen;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EditBillActivity extends AppCompatActivity {

    private Spinner spinnerEditMonth;
    private EditText etEditUnits;
    private TextView tvEditRebate;
    private SeekBar seekBarEditRebate;
    private Button btnUpdateBill, btnCancelEdit;

    private DBHelper dbHelper;
    private int billId;

    private String[] months = {
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_bill);

        spinnerEditMonth = findViewById(R.id.spinnerEditMonth);
        etEditUnits = findViewById(R.id.etEditUnits);
        tvEditRebate = findViewById(R.id.tvEditRebate);
        seekBarEditRebate = findViewById(R.id.seekBarEditRebate);
        btnUpdateBill = findViewById(R.id.btnUpdateBill);
        btnCancelEdit = findViewById(R.id.btnCancelEdit);

        dbHelper = new DBHelper(this);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerEditMonth.setAdapter(adapter);

        billId = getIntent().getIntExtra("bill_id", -1);

        seekBarEditRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {

                        tvEditRebate.setText("Rebate: " + progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        loadExistingBill();

        btnUpdateBill.setOnClickListener(v -> updateBill());

        btnCancelEdit.setOnClickListener(v -> finish());
    }

    private void loadExistingBill() {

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

                int rebate = cursor.getInt(
                        cursor.getColumnIndexOrThrow("rebate_percentage"));

                for (int i = 0; i < months.length; i++) {
                    if (months[i].equalsIgnoreCase(month)) {
                        spinnerEditMonth.setSelection(i);
                        break;
                    }
                }

                etEditUnits.setText(String.valueOf(units));
                seekBarEditRebate.setProgress(rebate);

            } else {
                Toast.makeText(this,
                        "Bill record not found.",
                        Toast.LENGTH_SHORT).show();
                finish();
            }

            cursor.close();
        }
    }

    private void updateBill() {

        String month = spinnerEditMonth.getSelectedItem().toString();
        String unitsInput = etEditUnits.getText().toString().trim();

        if (unitsInput.isEmpty()) {
            etEditUnits.setError("Please enter electricity units.");
            etEditUnits.requestFocus();
            return;
        }

        int units;

        try {
            units = Integer.parseInt(unitsInput);
        } catch (NumberFormatException e) {
            etEditUnits.setError("Please enter a valid number.");
            etEditUnits.requestFocus();
            return;
        }

        if (units < 1 || units > 1000) {
            etEditUnits.setError("Units must be between 1 and 1000.");
            etEditUnits.requestFocus();
            return;
        }

        int rebate = seekBarEditRebate.getProgress();

        double totalCharges = calculateCharges(units);

        double finalCost = totalCharges -
                (totalCharges * rebate / 100.0);

        int result = dbHelper.updateBill(
                billId,
                month,
                units,
                totalCharges,
                rebate,
                finalCost
        );

        if (result > 0) {

            Toast.makeText(this,
                    "Bill updated successfully!",
                    Toast.LENGTH_SHORT).show();

            finish();

        } else {

            Toast.makeText(this,
                    "Unable to update bill.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private double calculateCharges(int units) {

        double total = 0;

        if (units <= 200) {
            total = units * 0.218;

        } else if (units <= 300) {
            total = (200 * 0.218) +
                    ((units - 200) * 0.334);

        } else if (units <= 600) {
            total = (200 * 0.218) +
                    (100 * 0.334) +
                    ((units - 300) * 0.516);

        } else if (units <= 900) {
            total = (200 * 0.218) +
                    (100 * 0.334) +
                    (300 * 0.516) +
                    ((units - 600) * 0.546);

        } else {
            total = (200 * 0.218) +
                    (100 * 0.334) +
                    (300 * 0.516) +
                    (300 * 0.546) +
                    ((units - 900) * 0.546);
        }

        return total;
    }
}
