package delivery;

public final class Point {
    public static final int MIN_COORD = 1;
    public static final int MAX_COORD = 100;
    private static final int WALK_TIME = 30;    // секунд на 1 у.е. расстояния

    private final int x;
    private final int y;

    public Point(int x, int y) {
        if (x < MIN_COORD || x > MAX_COORD || y < MIN_COORD || y > MAX_COORD) {
            throw new IllegalArgumentException("Координаты (" + x + ", " + y
                    + ") должны быть от " + MIN_COORD + " до " + MAX_COORD);
        }
        this.x = x;
        this.y = y;
    }

    long walkTimeTo(Point other) {
        return Math.round(Math.hypot(x - other.x, y - other.y) * WALK_TIME);
    }

    @Override
    public String toString() {return "(" + x + ", " + y + ")";}
}
