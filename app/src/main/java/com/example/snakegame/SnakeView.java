package com.example.snakegame;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Point;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import java.util.ArrayList;
import java.util.Random;

public class SnakeView extends SurfaceView implements Runnable, SurfaceHolder.Callback {

    private Thread thread;
    private volatile boolean isPlaying = false;
    private volatile boolean isGameOver = false;
    private volatile boolean isInitialized = false; // ← NUEVO: bandera de seguridad

    private final int CELL_SIZE = 50;
    private int numCellsX, numCellsY;

    private final ArrayList<Point> snake = new ArrayList<>();
    private final Point food = new Point();
    private volatile int direction = 0;
    private volatile int nextDirection = 0;
    private int score = 0;

    private Paint paintSnake, paintFood, paintText, paintBg, paintHead;
    private SurfaceHolder holder;
    private final Random random = new Random();

    private float touchStartX, touchStartY;
    private long lastUpdate = 0;
    private final int SPEED = 200;

    public SnakeView(Context context, AttributeSet attrs) {
        super(context, attrs);
        holder = getHolder();
        holder.addCallback(this);
        initPaints();
    }

    private void initPaints() {
        paintSnake = new Paint();
        paintSnake.setColor(Color.parseColor("#4CAF50"));

        paintHead = new Paint();
        paintHead.setColor(Color.parseColor("#81C784"));

        paintFood = new Paint();
        paintFood.setColor(Color.parseColor("#F44336"));

        paintText = new Paint();
        paintText.setColor(Color.WHITE);
        paintText.setTextSize(60);
        paintText.setTextAlign(Paint.Align.CENTER);

        paintBg = new Paint();
        paintBg.setColor(Color.parseColor("#1A1A2E"));
    }

    private synchronized void initGame() {
        if (getWidth() == 0 || getHeight() == 0) return; // ← Seguridad

        numCellsX = getWidth() / CELL_SIZE;
        numCellsY = getHeight() / CELL_SIZE;

        snake.clear();
        snake.add(new Point(numCellsX / 2, numCellsY / 2));
        snake.add(new Point(numCellsX / 2 - 1, numCellsY / 2));
        snake.add(new Point(numCellsX / 2 - 2, numCellsY / 2));

        direction = 0;
        nextDirection = 0;
        score = 0;
        isGameOver = false;
        spawnFood();
        isInitialized = true; // ← Marcar como listo
    }

    private void spawnFood() {
        boolean onSnake;
        do {
            onSnake = false;
            food.set(random.nextInt(numCellsX), random.nextInt(numCellsY));
            for (Point p : snake) {
                if (p.equals(food)) {
                    onSnake = true;
                    break;
                }
            }
        } while (onSnake);
    }

    @Override
    public void run() {
        while (isPlaying) {
            // ← CLAVE: no hacer nada hasta estar inicializado
            if (!isInitialized) {
                try { Thread.sleep(50); } catch (InterruptedException e) { return; }
                continue;
            }

            long now = System.currentTimeMillis();
            if (now - lastUpdate >= SPEED) {
                lastUpdate = now;
                if (!isGameOver) update();
            }
            draw();
            try { Thread.sleep(16); } catch (InterruptedException e) { return; }
        }
    }

    private synchronized void update() {
        if (snake.isEmpty()) return; // ← Doble seguridad

        direction = nextDirection;
        Point head = snake.get(0);
        Point newHead = new Point(head);

        switch (direction) {
            case 0: newHead.x++; break;
            case 1: newHead.x--; break;
            case 2: newHead.y--; break;
            case 3: newHead.y++; break;
        }

        // Colisión con paredes
        if (newHead.x < 0 || newHead.x >= numCellsX ||
                newHead.y < 0 || newHead.y >= numCellsY) {
            isGameOver = true;
            return;
        }

        // Colisión consigo misma
        for (int i = 1; i < snake.size(); i++) {
            if (snake.get(i).equals(newHead)) {
                isGameOver = true;
                return;
            }
        }

        snake.add(0, newHead);

        if (newHead.equals(food)) {
            score += 10;
            spawnFood();
        } else {
            snake.remove(snake.size() - 1);
        }
    }

    private void draw() {
        if (!holder.getSurface().isValid()) return;

        Canvas canvas = null;
        try {
            canvas = holder.lockCanvas();
            if (canvas == null) return;

            // Fondo
            canvas.drawRect(0, 0, getWidth(), getHeight(), paintBg);

            // Grid
            Paint gridPaint = new Paint();
            gridPaint.setColor(Color.parseColor("#222244"));
            gridPaint.setStrokeWidth(1);
            for (int x = 0; x <= numCellsX; x++)
                canvas.drawLine(x * CELL_SIZE, 0, x * CELL_SIZE, getHeight(), gridPaint);
            for (int y = 0; y <= numCellsY; y++)
                canvas.drawLine(0, y * CELL_SIZE, getWidth(), y * CELL_SIZE, gridPaint);

            // Serpiente
            synchronized (this) {
                for (int i = 0; i < snake.size(); i++) {
                    Point p = snake.get(i);
                    Paint paint = (i == 0) ? paintHead : paintSnake;
                    int margin = 3;
                    canvas.drawRoundRect(
                            p.x * CELL_SIZE + margin,
                            p.y * CELL_SIZE + margin,
                            (p.x + 1) * CELL_SIZE - margin,
                            (p.y + 1) * CELL_SIZE - margin,
                            10, 10, paint
                    );
                }

                // Comida
                int margin = 5;
                canvas.drawOval(
                        food.x * CELL_SIZE + margin,
                        food.y * CELL_SIZE + margin,
                        (food.x + 1) * CELL_SIZE - margin,
                        (food.y + 1) * CELL_SIZE - margin,
                        paintFood
                );
            }

            // Score
            paintText.setTextSize(50);
            canvas.drawText("Score: " + score, getWidth() / 2f, 70, paintText);

            // Game Over
            if (isGameOver) {
                paintText.setTextSize(90);
                canvas.drawText("GAME OVER", getWidth() / 2f, getHeight() / 2f - 60, paintText);
                paintText.setTextSize(50);
                canvas.drawText("Puntos: " + score, getWidth() / 2f, getHeight() / 2f + 20, paintText);
                paintText.setTextSize(40);
                canvas.drawText("Toca para reiniciar", getWidth() / 2f, getHeight() / 2f + 90, paintText);
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (canvas != null) {
                try { holder.unlockCanvasAndPost(canvas); }
                catch (Exception e) { e.printStackTrace(); }
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                touchStartX = event.getX();
                touchStartY = event.getY();
                break;
            case MotionEvent.ACTION_UP:
                if (isGameOver) {
                    initGame();
                    return true;
                }
                float dx = event.getX() - touchStartX;
                float dy = event.getY() - touchStartY;
                if (Math.abs(dx) > Math.abs(dy)) {
                    if (dx > 0 && direction != 1) nextDirection = 0;
                    else if (dx < 0 && direction != 0) nextDirection = 1;
                } else {
                    if (dy < 0 && direction != 3) nextDirection = 2;
                    else if (dy > 0 && direction != 2) nextDirection = 3;
                }
                break;
        }
        return true;
    }

    public void resume() {
        isPlaying = true;
        thread = new Thread(this);
        thread.start();
    }

    public void pause() {
        isPlaying = false;
        if (thread != null) {
            try { thread.join(); } catch (InterruptedException e) { e.printStackTrace(); }
        }
    }

    @Override
    public void surfaceCreated(SurfaceHolder h) {
        // Esperar surfaceChanged que ya tiene el tamaño
    }

    @Override
    public void surfaceChanged(SurfaceHolder h, int format, int width, int height) {
        initGame();      // ← Aquí ya tenemos width y height correctos
        if (!isPlaying) {
            resume();
        }
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder h) {
        pause();
    }
}