package co.eci.snake.concurrency;

import co.eci.snake.core.Board;
import co.eci.snake.core.Direction;
import co.eci.snake.core.Snake;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public final class SnakeRunner implements Runnable {
    private final Snake snake;
    private final Board board;
    private final int baseSleepMs = 80;
    private final int turboSleepMs = 40;
    private final AtomicInteger turboTicks = new AtomicInteger(0);

    private volatile boolean paused = false;
    private final Object pauseLock = new Object();

    public SnakeRunner(Snake snake, Board board) {
        this.snake = snake;
        this.board = board;
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                checkPaused();

                maybeTurn();
                var res = board.step(snake);

                if (res == Board.MoveResult.HIT_OBSTACLE) {
                    randomTurn();
                } else if (res == Board.MoveResult.ATE_TURBO) {
                    turboTicks.set(100);
                }

                int sleep = (turboTicks.get() > 0) ? turboSleepMs : baseSleepMs;
                if (turboTicks.get() > 0) turboTicks.decrementAndGet();

                sleepWithPauseCheck(sleep);
            }
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }

    private void checkPaused() throws InterruptedException {
        synchronized (pauseLock) {
            while (paused) {
                pauseLock.wait();
            }
        }
    }

    private void sleepWithPauseCheck(long millis) throws InterruptedException {
        long remaining = millis;
        while (remaining > 0) {
            long chunk = Math.min(remaining, 50);
            Thread.sleep(chunk);
            remaining -= chunk;

            if (paused) {
                checkPaused();
            }
        }
    }

    private void maybeTurn() {
        double p = (turboTicks.get() > 0) ? 0.05 : 0.10;
        if (ThreadLocalRandom.current().nextDouble() < p) randomTurn();
    }

    private void randomTurn() {
        var dirs = Direction.values();
        snake.turn(dirs[ThreadLocalRandom.current().nextInt(dirs.length)]);
    }

    public void pause() {
        paused = true;
    }

    public void resume() {
        paused = false;
        synchronized (pauseLock) {
            pauseLock.notifyAll();
        }
    }

    public boolean isTurboActive() {
        return turboTicks.get() > 0;
    }

    public int getTurboTicks() {
        return turboTicks.get();
    }

    public Snake getSnake() {
        return snake;
    }

    public boolean isPaused() {
        return paused;
    }
}