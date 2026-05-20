package com.example.laba6;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        Button btnStart = findViewById(R.id.btnStart);
        Button btnStats = findViewById(R.id.btnStats);
        Button btnExit = findViewById(R.id.btnExit);

        btnStart.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, GameActivity.class));
        });

        btnStats.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, StatsActivity.class));
        });

        btnExit.setOnClickListener(v -> finish());
    }
}