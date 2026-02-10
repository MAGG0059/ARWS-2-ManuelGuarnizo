package co.eci.snake.core;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public final class Board {
    private final int width;
    private final int height;

    private final Set<Position> mice = ConcurrentHashMap.newKeySet();
    private final Set<Position> obstacles = ConcurrentHashMap.newKeySet();
    private final Set<Position> turbo = ConcurrentHashMap.newKeySet();
    private final Map<Position, Position> teleports = new ConcurrentHashMap<>();

    private final Set<Position> temporaryReserved = ConcurrentHashMap.newKeySet();

    public enum MoveResult { MOVED, ATE_MOUSE, HIT_OBSTACLE, ATE_TURBO, TELEPORTED }

    public Board(int width, int height) {
        if (width <= 0 || height <= 0) throw new IllegalArgumentException("Board dimensions must be positive");
        this.width = width;
        this.height = height;

        synchronized(this) {
            for (int i=0;i<6;i++) mice.add(randomEmptySync());
            for (int i=0;i<4;i++) obstacles.add(randomEmptySync());
            for (int i=0;i<3;i++) turbo.add(randomEmptySync());
            createTeleportPairs(2);
        }
    }

    public int width() { return width; }
    public int height() { return height; }

    public Set<Position> mice() { return new HashSet<>(mice); }
    public Set<Position> obstacles() { return new HashSet<>(obstacles); }
    public Set<Position> turbo() { return new HashSet<>(turbo); }
    public Map<Position, Position> teleports() { return new HashMap<>(teleports); }

    public MoveResult step(Snake snake) {
        Objects.requireNonNull(snake, "snake");
        var head = snake.head();
        var dir = snake.direction();
        Position next = new Position(head.x() + dir.dx, head.y() + dir.dy).wrap(width, height);

        boolean ateMouse = false;
        boolean ateTurbo = false;
        boolean teleported = false;

        synchronized(this) {
            if (obstacles.contains(next)) return MoveResult.HIT_OBSTACLE;

            if (teleports.containsKey(next)) {
                next = teleports.get(next);
                teleported = true;
            }

            ateMouse = mice.remove(next);
            ateTurbo = turbo.remove(next);

            if (ateMouse) {
                mice.add(randomEmptySync());
                obstacles.add(randomEmptySync());
                if (ThreadLocalRandom.current().nextDouble() < 0.2) turbo.add(randomEmptySync());
            }
        }

        snake.advance(next, ateMouse);

        if (ateTurbo) return MoveResult.ATE_TURBO;
        if (ateMouse) return MoveResult.ATE_MOUSE;
        if (teleported) return MoveResult.TELEPORTED;
        return MoveResult.MOVED;
    }

    private void createTeleportPairs(int pairs) {
        for (int i=0;i<pairs;i++) {
            Position a = randomEmptySync();
            Position b = randomEmptySync();
            teleports.put(a, b);
            teleports.put(b, a);
        }
    }

    private Position randomEmpty() {
        var rnd = ThreadLocalRandom.current();
        Position p;
        int guard = 0;

        do {
            p = new Position(rnd.nextInt(width), rnd.nextInt(height));
            guard++;

            if (guard > width*height*2) {
                return findAnyEmptySync();
            }

            boolean occupied = mice.contains(p) || obstacles.contains(p) ||
                    turbo.contains(p) || teleports.containsKey(p) ||
                    temporaryReserved.contains(p);

            if (!occupied) {
                boolean reserved = temporaryReserved.add(p);
                if (reserved) {
                    return p;
                }
            }

        } while (true);
    }

    private synchronized Position randomEmptySync() {
        Position p = randomEmpty();
        temporaryReserved.remove(p);
        return p;
    }

    private synchronized Position findAnyEmptySync() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Position p = new Position(x, y);
                if (!mice.contains(p) && !obstacles.contains(p) &&
                        !turbo.contains(p) && !teleports.containsKey(p)) {
                    return p;
                }
            }
        }
        return new Position(0, 0);
    }
}