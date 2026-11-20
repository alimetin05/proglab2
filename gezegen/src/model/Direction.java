package model;

public enum Direction {
    E(1, 0),
    S(0, 1),
    W(-1, 0),
    N(0, -1);

    private final int dx;
    private final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    public int get_dx() { return dx; }
    public int get_dy() { return dy; }

    public Direction turn_right() {
        Direction[] dirs = values();
        return dirs[(this.ordinal() + 1) % 4];
    }

    public Direction turn_left() {
        Direction[] dirs = values();
        return dirs[(this.ordinal() + 3) % 4];
    }
}
