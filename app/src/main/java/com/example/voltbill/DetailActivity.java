package com.example.voltbill;

import android.os.Bundle;
import android.database.Cursor;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    Spinner spinnerDetailMonth;
    EditText etDetailUnits;

    SeekBar seekBarDetailRebate;

    TextView tvDetailRebate;
    TextView tvDetailTotal;
    TextView tvDetailFinal;

    Button btnUpdateBill;
    Button btnDeleteBill;
    Button btnDetailBack;

    DatabaseHelper dbHelper;

    int billId;
    int rebatePercentage;

    double totalCharges;
    double finalCost;

    String[] months = {
            "January", "February", "March",
            "April", "May", "June",
            "July", "August", "September",
            "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        // Connect XML components
        spinnerDetailMonth = findViewById(R.id.spinnerDetailMonth);
        etDetailUnits = findViewById(R.id.etDetailUnits);

        seekBarDetailRebate = findViewById(R.id.seekBarDetailRebate);

        tvDetailRebate = findViewById(R.id.tvDetailRebate);
        tvDetailTotal = findViewById(R.id.tvDetailTotal);
        tvDetailFinal = findViewById(R.id.tvDetailFinal);

        btnUpdateBill = findViewById(R.id.btnUpdateBill);
        btnDeleteBill = findViewById(R.id.btnDeleteBill);
        btnDetailBack = findViewById(R.id.btnDetailBack);

        dbHelper = new DatabaseHelper(this);

        // Get selected bill ID
        billId = getIntent().getIntExtra("bill_id", -1);

        // Setup month spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerDetailMonth.setAdapter(adapter);

        // Rebate slider
        seekBarDetailRebate.setMax(5);

        seekBarDetailRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        rebatePercentage = progress;
                        tvDetailRebate.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        // Load selected bill
        if (billId == -1 || !loadBillDetails()) {

            Toast.makeText(
                    this,
                    "Bill record not found!",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        // Update button
        btnUpdateBill.setOnClickListener(v -> updateBill());

        // Delete button
        btnDeleteBill.setOnClickListener(v -> confirmDelete());

        // Back button
        btnDetailBack.setOnClickListener(v -> finish());
    }

    // Load bill information
    private boolean loadBillDetails() {

        Cursor cursor = dbHelper.getBillById(billId);

        if (cursor == null) {
            return false;
        }

        boolean found = false;

        try {

            if (cursor.moveToFirst()) {

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow("month")
                );

                int units = cursor.getInt(
                        cursor.getColumnIndexOrThrow("units")
                );

                totalCharges = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("total_charges")
                );

                rebatePercentage = cursor.getInt(
                        cursor.getColumnIndexOrThrow("rebate")
                );

                finalCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("final_cost")
                );

                // Set selected month
                for (int i = 0; i < months.length; i++) {

                    if (months[i].equals(month)) {
                        spinnerDetailMonth.setSelection(i);
                        break;
                    }
                }

                // Set electricity units
                etDetailUnits.setText(String.valueOf(units));

                // Set rebate
                seekBarDetailRebate.setProgress(rebatePercentage);
                tvDetailRebate.setText(rebatePercentage + "%");

                displayResult();

                found = true;
            }

        } finally {
            cursor.close();
        }

        return found;
    }

    // Calculate electricity charges
    private void calculateCharges(int units) {

        totalCharges = 0;

        int remainingUnits = units;

        // First 200 kWh
        int block1 = Math.min(remainingUnits, 200);
        totalCharges += block1 * 0.218;
        remainingUnits -= block1;

        // Next 100 kWh
        int block2 = Math.min(remainingUnits, 100);
        totalCharges += block2 * 0.334;
        remainingUnits -= block2;

        // Next 300 kWh
        int block3 = Math.min(remainingUnits, 300);
        totalCharges += block3 * 0.516;
        remainingUnits -= block3;

        // Next 400 kWh
        int block4 = Math.min(remainingUnits, 400);
        totalCharges += block4 * 0.546;

        // Calculate rebate
        double rebateAmount =
                totalCharges * rebatePercentage / 100.0;

        finalCost = totalCharges - rebateAmount;
    }

    // Display calculation result
    private void displayResult() {

        tvDetailTotal.setText(
                String.format(
                        Locale.US,
                        "Total Charges: RM %.2f",
                        totalCharges
                )
        );

        tvDetailFinal.setText(
                String.format(
                        Locale.US,
                        "Final Cost: RM %.2f",
                        finalCost
                )
        );
    }

    // Update bill
    private void updateBill() {

        String unitInput =
                etDetailUnits.getText().toString().trim();

        if (unitInput.isEmpty()) {

            etDetailUnits.setError(
                    "Please enter electricity units"
            );

            etDetailUnits.requestFocus();
            return;
        }

        int units;

        try {

            units = Integer.parseInt(unitInput);

        } catch (NumberFormatException e) {

            etDetailUnits.setError(
                    "Please enter a valid number"
            );

            return;
        }

        if (units < 1 || units > 1000) {

            etDetailUnits.setError(
                    "Units must be between 1 and 1000"
            );

            return;
        }

        String month =
                spinnerDetailMonth.getSelectedItem().toString();

        calculateCharges(units);

        boolean updated = dbHelper.updateBill(
                billId,
                month,
                units,
                totalCharges,
                rebatePercentage,
                finalCost
        );

        if (updated) {

            Toast.makeText(
                    this,
                    "Bill updated successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {

            Toast.makeText(
                    this,
                    "Failed to update bill!",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Delete confirmation
    private void confirmDelete() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage(
                        "Are you sure you want to delete this bill?"
                )
                .setPositiveButton(
                        "Yes",
                        (dialog, which) -> deleteBill()
                )
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Delete bill
    private void deleteBill() {

        boolean deleted = dbHelper.deleteBill(billId);

        if (deleted) {

            Toast.makeText(
                    this,
                    "Bill deleted successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {

            Toast.makeText(
                    this,
                    "Failed to delete bill!",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
