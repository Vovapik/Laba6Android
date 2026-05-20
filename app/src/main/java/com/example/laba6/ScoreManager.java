package com.example.laba6;

import android.content.Context;
import android.content.SharedPreferences;

public class ScoreManager {
    private static final String PREF_NAME = "GamePrefs";
    private static final String KEY_BEST_SCORE = "BestScore";

    private final SharedPreferences prefs;

    public ScoreManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public int getBestScore() {
        return prefs.getInt(KEY_BEST_SCORE, 0);
    }

    public boolean saveScoreIfBest(int score) {
        int currentBest = getBestScore();
        if (score > currentBest) {
            prefs.edit().putInt(KEY_BEST_SCORE, score).apply();
            return true;
        }
        return false;
    }
}