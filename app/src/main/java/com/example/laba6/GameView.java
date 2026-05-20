package com.example.laba6;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.Choreographer;
import android.view.MotionEvent;
import android.view.View;
import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class GameView extends View {

    public interface GameOverListener {
        void onGameOver(int score);
    }

    private GameOverListener listener;

    public void setGameOverListener(GameOverListener listener) {
        this.listener = listener;
    }

    private float playerX = 0f;
    private float playerY = 0f;
    private final float playerRadius = 70f;

    private List<Meteor> meteors = new ArrayList<>();
    private List<Star> stars = new ArrayList<>();
    private List<PurpleBonus> purpleBonuses = new ArrayList<>();

    private Random random = new Random();
    private int screenWidth, screenHeight;

    private Paint textPaintLeft;
    private Paint textPaintRight;
    private Paint textPaintCenter;

    private Bitmap playerBitmap;
    private Bitmap meteorBitmap;
    private Bitmap starBitmap;
    private Bitmap purpleBitmap;

    private RectF drawRect = new RectF();
    private Paint auraPaint;

    private int lives = 3;
    private int score = 0;
    private int spawnRate = 30;
    private int spawnCounter = 0;
    private int starSpawnCounter = 0;
    private int purpleSpawnCounter = 0;

    private boolean isSlowMo = false;
    private int slowMoTimer = 0;
    private float speedMultiplier = 1.0f;
    private boolean isGameOver = false;

    private final Choreographer.FrameCallback frameCallback = new Choreographer.FrameCallback() {
        @Override
        public void doFrame(long frameTimeNanos) {
            update();
            invalidate();
            Choreographer.getInstance().postFrameCallback(this);
        }
    };

    public GameView(Context context) {
        super(context);
        init();
    }

    private void init() {
        playerBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.ship);
        meteorBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.meteor);
        starBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.star);
        purpleBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.clock);

        auraPaint = new Paint();
        auraPaint.setColor(Color.CYAN);
        auraPaint.setAlpha(100);
        auraPaint.setAntiAlias(true);

        textPaintLeft = new Paint();
        textPaintLeft.setColor(Color.WHITE);
        textPaintLeft.setTextSize(60f);
        textPaintLeft.setAntiAlias(true);
        textPaintLeft.setTextAlign(Paint.Align.LEFT);

        textPaintRight = new Paint();
        textPaintRight.setColor(Color.WHITE);
        textPaintRight.setTextSize(60f);
        textPaintRight.setAntiAlias(true);
        textPaintRight.setTextAlign(Paint.Align.RIGHT);

        textPaintCenter = new Paint();
        textPaintCenter.setColor(Color.CYAN);
        textPaintCenter.setTextSize(50f);
        textPaintCenter.setAntiAlias(true);
        textPaintCenter.setTextAlign(Paint.Align.CENTER);

        Choreographer.getInstance().postFrameCallback(frameCallback);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        screenWidth = w;
        screenHeight = h;
        playerX = screenWidth / 2f;
        playerY = screenHeight - 200f;
    }

    private void update() {
        if (isGameOver) return;

        if (isSlowMo) {
            slowMoTimer--;
            if (slowMoTimer <= 0) isSlowMo = false;
        }

        spawnCounter++;
        starSpawnCounter++;
        purpleSpawnCounter++;

        if (spawnCounter >= spawnRate * (isSlowMo ? 1.5f : 1f)) {
            spawnMeteor();
            spawnCounter = 0;
        }
        if (starSpawnCounter >= 90) {
            spawnStar();
            starSpawnCounter = 0;
        }
        if (purpleSpawnCounter >= 300) {
            spawnPurpleBonus();
            purpleSpawnCounter = 0;
        }

        float currentSlowMoMultiplier = isSlowMo ? 0.4f : 1.0f;

        Iterator<Meteor> meteorIterator = meteors.iterator();
        while (meteorIterator.hasNext()) {
            Meteor m = meteorIterator.next();
            m.y += m.speed * currentSlowMoMultiplier;

            if (checkCollision(playerX, playerY, playerRadius, m.x, m.y, m.radius)) {
                meteorIterator.remove();
                lives--;
                if (lives <= 0) {
                    isGameOver = true;
                    if (listener != null) {
                        listener.onGameOver(score);
                    }
                }
                continue;
            }
            if (m.y - m.radius > screenHeight) {
                meteorIterator.remove();
                score += 10;
                increaseDifficulty();
            }
        }

        Iterator<Star> starIterator = stars.iterator();
        while (starIterator.hasNext()) {
            Star s = starIterator.next();
            s.y += s.speed * currentSlowMoMultiplier;

            if (checkCollision(playerX, playerY, playerRadius, s.x, s.y, s.radius)) {
                starIterator.remove();
                score += 50;
                increaseDifficulty();
                continue;
            }
            if (s.y - s.radius > screenHeight) {
                starIterator.remove();
            }
        }

        Iterator<PurpleBonus> purpleIterator = purpleBonuses.iterator();
        while (purpleIterator.hasNext()) {
            PurpleBonus p = purpleIterator.next();
            p.y += p.speed * currentSlowMoMultiplier;

            if (checkCollision(playerX, playerY, playerRadius, p.x, p.y, p.radius)) {
                purpleIterator.remove();
                score += 20;
                isSlowMo = true;
                slowMoTimer = 180;
                continue;
            }
            if (p.y - p.radius > screenHeight) {
                purpleIterator.remove();
            }
        }
    }

    private boolean checkCollision(float px, float py, float pr, float ox, float oy, float or) {
        float dx = px - ox;
        float dy = py - oy;
        float distanceSquared = dx * dx + dy * dy;
        return distanceSquared < ((pr + or) * (pr + or));
    }

    private void increaseDifficulty() {
        speedMultiplier = 1.0f + (score / 500f);
        spawnRate = Math.max(10, 30 - (score / 50));
    }

    private void spawnMeteor() {
        float radius = 30f + random.nextFloat() * 50f;
        float x = radius + random.nextFloat() * (screenWidth - 2 * radius);
        meteors.add(new Meteor(x, -radius, radius, (10f + random.nextFloat() * 15f) * speedMultiplier));
    }

    private void spawnStar() {
        float radius = 35f + random.nextFloat() * 25f;
        float x = radius + random.nextFloat() * (screenWidth - 2 * radius);
        stars.add(new Star(x, -radius, radius, (15f + random.nextFloat() * 10f) * speedMultiplier));
    }

    private void spawnPurpleBonus() {
        float radius = 25f + random.nextFloat() * 15f;
        float x = radius + random.nextFloat() * (screenWidth - 2 * radius);
        purpleBonuses.add(new PurpleBonus(x, -radius, radius, (12f + random.nextFloat() * 10f) * speedMultiplier));
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Color.BLACK);

        if (isSlowMo) canvas.drawCircle(playerX, playerY, playerRadius + 20f, auraPaint);

        drawRect.set(playerX - playerRadius, playerY - playerRadius, playerX + playerRadius, playerY + playerRadius);
        canvas.drawBitmap(playerBitmap, null, drawRect, null);

        for (Meteor m : meteors) {
            drawRect.set(m.x - m.radius, m.y - m.radius, m.x + m.radius, m.y + m.radius);
            canvas.drawBitmap(meteorBitmap, null, drawRect, null);
        }

        for (Star s : stars) {
            drawRect.set(s.x - s.radius, s.y - s.radius, s.x + s.radius, s.y + s.radius);
            canvas.drawBitmap(starBitmap, null, drawRect, null);
        }

        for (PurpleBonus p : purpleBonuses) {
            drawRect.set(p.x - p.radius, p.y - p.radius, p.x + p.radius, p.y + p.radius);
            canvas.drawBitmap(purpleBitmap, null, drawRect, null);
        }

        canvas.drawText("Життя: " + lives, 50f, 100f, textPaintLeft);
        canvas.drawText("Бали: " + score, screenWidth - 50f, 100f, textPaintRight);

        if (isSlowMo) {
            canvas.drawText("УПОВІЛЬНЕННЯ!", screenWidth / 2f, 100f, textPaintCenter);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getAction();
        if (!isGameOver && (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE)) {
            playerX = event.getX();
        }
        return true;
    }
}