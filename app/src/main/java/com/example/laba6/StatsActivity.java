package com.example.laba6;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class StatsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        TextView tvBestScore = findViewById(R.id.tvStatsBestScore);
        Button btnBack = findViewById(R.id.btnBackFromStats);

        ScoreManager scoreManager = new ScoreManager(this);
        int bestScore = scoreManager.getBestScore();

        tvBestScore.setText("Найкращий рахунок: " + bestScore);

        btnBack.setOnClickListener(v -> finish());
    }
}