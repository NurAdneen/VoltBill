package com.example.voltbill;

import android.os.Bundle;
import android.content.Intent;
import android.database.Cursor;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    ListView listViewBills;
    Button btnBack;

    DatabaseHelper dbHelper;

    ArrayList<String> billList;
    ArrayList<Integer> billIds;

    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listViewBills = findViewById(R.id.listViewBills);
        btnBack = findViewById(R.id.btnBack);

        dbHelper = new DatabaseHelper(this);

        billList = new ArrayList<>();
        billIds = new ArrayList<>();

        // Load saved bills
        loadBills();

        // Back button
        btnBack.setOnClickListener(v -> finish());

        // Open Detail Page
        listViewBills.setOnItemClickListener(
                (parent, view, position, id) -> {

                    int selectedId = billIds.get(position);

                    Intent intent = new Intent(
                            HistoryActivity.this,
                            DetailActivity.class
                    );

                    intent.putExtra("bill_id", selectedId);

                    startActivity(intent);
                }
        );
    }

    // Display saved bills
    private void loadBills() {

        billList.clear();
        billIds.clear();

        Cursor cursor = dbHelper.getAllBills();

        if (cursor != null) {

            try {

                if (cursor.moveToFirst()) {

                    do {

                        int id = cursor.getInt(
                                cursor.getColumnIndexOrThrow("id")
                        );

                        String month = cursor.getString(
                                cursor.getColumnIndexOrThrow("month")
                        );

                        double finalCost = cursor.getDouble(
                                cursor.getColumnIndexOrThrow("final_cost")
                        );

                        billIds.add(id);

                        String display = String.format(
                                Locale.US,
                                "%s     -     RM %.2f",
                                month,
                                finalCost
                        );

                        billList.add(display);

                    } while (cursor.moveToNext());
                }

            } finally {
                cursor.close();
            }
        }

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                billList
        );

        listViewBills.setAdapter(adapter);

        if (billList.isEmpty()) {

            Toast.makeText(
                    this,
                    "No saved bills yet!",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Refresh history when returning from Detail Page
    @Override
    protected void onResume() {
        super.onResume();

        if (dbHelper != null && listViewBills != null) {
            loadBills();
        }
    }
}
