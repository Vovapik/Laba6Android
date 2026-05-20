package com.example.laba6;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class GameOverActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_over);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        TextView tvScore = findViewById(R.id.tvScore);
        TextView tvBestScore = findViewById(R.id.tvBestScore);
        Button btnMenu = findViewById(R.id.btnMenu);

        int score = getIntent().getIntExtra("FINAL_SCORE", 0);
        tvScore.setText("Рахунок: " + score);

        ScoreManager scoreManager = new ScoreManager(this);

        boolean isNewRecord = scoreManager.saveScoreIfBest(score);

        int bestScore = scoreManager.getBestScore();

        if (isNewRecord) {
            tvBestScore.setText("НОВИЙ РЕКОРД: " + bestScore);
        } else {
            tvBestScore.setText("Рекорд: " + bestScore);
        }

        btnMenu.setOnClickListener(v -> finish());
    }
}