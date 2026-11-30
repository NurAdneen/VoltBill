package com.example.voltbill;

import android.content.Intent;
import android.os.Bundle;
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

    private DatabaseHelper dbHelper;

    private double lastTotalCharges = 0.0;
    private double lastFinalCost = 0.0;
    private int lastUnits = 0;
    private int rebatePercentage = 0;

    private boolean calculationDone = false;

    private String selectedMonth = "";

    private final String[] months = {
            "January", "February", "March",
            "April", "May", "June",
            "July", "August", "September",
            "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Database
        dbHelper = new DatabaseHelper(this);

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

        // Setup Month Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        // Setup Rebate SeekBar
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

                        calculationDone = false;
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        // Calculate Bill Button
        btnCalculate.setOnClickListener(v -> calculateBill());

        // Save Bill Button
        btnSave.setOnClickListener(v -> saveBill());

        // View History Button
        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    HistoryActivity.class
            );
            startActivity(intent);
        });

        // About Button
        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AboutActivity.class
            );
            startActivity(intent);
        });
    }

    // Calculate Electricity Bill
    private void calculateBill() {

        String unitsInput = etUnits.getText().toString().trim();

        if (unitsInput.isEmpty()) {
            etUnits.setError("Please enter electricity usage");
            etUnits.requestFocus();
            return;
        }

        int units;

        try {
            units = Integer.parseInt(unitsInput);
        } catch (NumberFormatException e) {
            etUnits.setError("Please enter a valid number");
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000 kWh");
            etUnits.requestFocus();
            return;
        }

        selectedMonth = spinnerMonth.getSelectedItem().toString();

        // Calculate total charges using progressive rates
        lastTotalCharges = calculateTotalCharges(units);

        // Calculate rebate
        rebatePercentage = seekBarRebate.getProgress();

        double rebateAmount =
                lastTotalCharges * rebatePercentage / 100.0;

        lastFinalCost = lastTotalCharges - rebateAmount;

        lastUnits = units;

        // Display results
        tvTotalCharges.setText(
                String.format(
                        Locale.getDefault(),
                        "Total Charges: RM %.2f",
                        lastTotalCharges
                )
        );

        tvFinalCost.setText(
                String.format(
                        Locale.getDefault(),
                        "Final Cost: RM %.2f",
                        lastFinalCost
                )
        );

        calculationDone = true;

        Toast.makeText(
                this,
                "Bill calculated successfully!",
                Toast.LENGTH_SHORT
        ).show();
    }

    // Progressive Electricity Tariff Calculation
    private double calculateTotalCharges(int units) {

        double total = 0.0;

        if (units <= 200) {
            total = units * 0.218;
        }

        else if (units <= 300) {
            total = (200 * 0.218)
                    + ((units - 200) * 0.334);
        }

        else if (units <= 600) {
            total = (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);
        }

        else {
            total = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        }

        return total;
    }

    // Save Bill into SQLite Database
    private void saveBill() {

        if (!calculationDone) {
            Toast.makeText(
                    this,
                    "Please calculate your bill first!",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        boolean inserted = dbHelper.insertBill(
                selectedMonth,
                lastUnits,
                lastTotalCharges,
                rebatePercentage,
                lastFinalCost
        );

        if (inserted) {
            Toast.makeText(
                    this,
                    "Bill saved successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            calculationDone = false;

        } else {
            Toast.makeText(
                    this,
                    "Failed to save bill!",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
