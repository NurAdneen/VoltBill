package com.example.voltbill;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    private TextView tvGithub;
    private Button btnBackAbout;

    private static final String GITHUB_URL =
            "https://github.com/NurAdneen";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        tvGithub = findViewById(R.id.tvGithub);
        btnBackAbout = findViewById(R.id.btnBackAbout);

        // Open GitHub profile when clicked
        tvGithub.setOnClickListener(v -> {
            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(GITHUB_URL)
            );
            startActivity(intent);
        });

        // Return to previous page
        btnBackAbout.setOnClickListener(v -> finish());
    }
}
