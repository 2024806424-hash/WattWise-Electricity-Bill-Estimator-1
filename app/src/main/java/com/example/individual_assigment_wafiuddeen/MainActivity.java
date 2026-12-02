package com.example.individual_assigment_wafiuddeen;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.content.Intent;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // UI components
    private Spinner spinnerMonth;
    private EditText etUnits;
    private SeekBar seekBarRebate;
    private TextView tvRebate;
    private TextView tvTotalCharges;
    private TextView tvFinalCost;

    private Button btnCalculate;
    private Button btnSave;
    private Button btnHistory;
    private Button btnAbout;

    // Database
    private DBHelper dbHelper;

    // Calculation values
    private double totalCharges = 0.0;
    private double finalCost = 0.0;
    private int electricityUnits = 0;
    private int rebatePercentage = 0;

    private String selectedMonth = "";
    private boolean calculationCompleted = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialise database
        dbHelper = new DBHelper(this);

        // Connect XML components
        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);

        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnHistory = findViewById(R.id.btnHistory);
        btnAbout = findViewById(R.id.btnAbout);

        // Setup month spinner
        setupMonthSpinner();

        // Setup rebate slider
        setupRebateSlider();

        // Calculate button
        btnCalculate.setOnClickListener(v -> calculateElectricityBill());

        // Save button
        btnSave.setOnClickListener(v -> saveBill());

        // History button
        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    HistoryActivity.class
            );
            startActivity(intent);
        });

        // About button
        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AboutActivity.class
            );
            startActivity(intent);
        });
    }

    // Display months from January to December
    private void setupMonthSpinner() {

        String[] months = {
                "January", "February", "March",
                "April", "May", "June",
                "July", "August", "September",
                "October", "November", "December"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);
    }

    // Setup rebate slider from 0% to 5%
    private void setupRebateSlider() {

        seekBarRebate.setMax(5);
        seekBarRebate.setProgress(0);

        tvRebate.setText("0%");

        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        rebatePercentage = progress;
                        tvRebate.setText(progress + "%");

                        resetResults();
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );
    }

    // Calculate electricity bill
    private void calculateElectricityBill() {

        String unitsText = etUnits.getText().toString().trim();

        // Validate empty input
        if (unitsText.isEmpty()) {
            etUnits.setError("Please enter electricity usage.");
            etUnits.requestFocus();

            Toast.makeText(this,
                    "Electricity usage is required.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int units;

        try {
            units = Integer.parseInt(unitsText);
        } catch (NumberFormatException e) {
            etUnits.setError("Please enter a valid number.");
            etUnits.requestFocus();
            return;
        }

        // Validate electricity units
        if (units < 1 || units > 1000) {
            etUnits.setError("Usage must be between 1 and 1000 kWh.");
            etUnits.requestFocus();

            Toast.makeText(this,
                    "Please enter between 1 and 1000 kWh.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        // Get selected month
        selectedMonth = spinnerMonth.getSelectedItem().toString();

        // Get rebate percentage
        rebatePercentage = seekBarRebate.getProgress();

        electricityUnits = units;

        // Calculate charges
        totalCharges = calculateTotalCharges(units);

        // Calculate rebate
        double rebateAmount =
                totalCharges * rebatePercentage / 100.0;

        // Calculate final cost
        finalCost = totalCharges - rebateAmount;

        // Display results
        tvTotalCharges.setText(
                String.format(Locale.US,
                        "Total Charges: RM %.2f", totalCharges)
        );

        tvFinalCost.setText(
                String.format(Locale.US,
                        "Final Cost: RM %.2f", finalCost)
        );

        calculationCompleted = true;

        // Hide keyboard
        View view = this.getCurrentFocus();

        if (view != null) {
            InputMethodManager imm =
                    (InputMethodManager) getSystemService(
                            Context.INPUT_METHOD_SERVICE);

            if (imm != null) {
                imm.hideSoftInputFromWindow(
                        view.getWindowToken(), 0);
            }
        }

        Toast.makeText(this,
                "Electricity bill calculated successfully!",
                Toast.LENGTH_SHORT).show();
    }

    // Progressive block electricity calculation
    private double calculateTotalCharges(int units) {

        double charges = 0.0;

        // First 200 kWh: RM 0.218 per kWh
        if (units > 0) {
            int block1 = Math.min(units, 200);
            charges += block1 * 0.218;
        }

        // Next 100 kWh: RM 0.334 per kWh
        if (units > 200) {
            int block2 = Math.min(units - 200, 100);
            charges += block2 * 0.334;
        }

        // Next 300 kWh: RM 0.516 per kWh
        if (units > 300) {
            int block3 = Math.min(units - 300, 300);
            charges += block3 * 0.516;
        }

        // Remaining units up to 1000 kWh: RM 0.546 per kWh
        if (units > 600) {
            int block4 = Math.min(units - 600, 400);
            charges += block4 * 0.546;
        }

        return charges;
    }

    // Save bill into SQLite database
    private void saveBill() {

        if (!calculationCompleted) {
            Toast.makeText(this,
                    "Please calculate your bill first.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        long result = dbHelper.insertBill(
                selectedMonth,
                electricityUnits,
                totalCharges,
                rebatePercentage,
                finalCost
        );

        if (result != -1) {
            Toast.makeText(this,
                    "Bill saved successfully!",
                    Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this,
                    "Unable to save bill.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // Reset displayed results when rebate changes
    private void resetResults() {

        tvTotalCharges.setText("Total Charges: RM 0.00");
        tvFinalCost.setText("Final Cost: RM 0.00");

        calculationCompleted = false;
    }
}
