package model;

import body.Body;

public class Robot {
    private final int id;
    private final Body body;
    private int x;
    private int y;
    private Direction direction;
    private int energy;
    private RobotStatus status;

    public Robot(int id, Body body, int x, int y, int energy) {
        this.id = id;
        this.body = body;
        this.x = x;
        this.y = y;
        this.direction = Direction.E;
        this.energy = energy;
        this.status = RobotStatus.AKTIF;
    }

    public boolean is_active() {
        return status == RobotStatus.AKTIF;
    }

    // Delivered robots leave the map, out-of-energy robots remain as obstacles
    public boolean is_on_map() {
        return status == RobotStatus.AKTIF || status == RobotStatus.ENERJISIZ;
    }

    public boolean has_enough_energy(int amount) {
        return energy >= amount;
    }

    public void reduce_energy(int amount) {
        energy -= amount;
    }

    public void set_position(int new_x, int new_y) {
        x = new_x;
        y = new_y;
    }

    public void turn_right() {
        if (is_active()) {
            direction = direction.turn_right();
        }
    }

    public void turn_left() {
        if (is_active()) {
            direction = direction.turn_left();
        }
    }

    public void set_out_of_energy() {
        status = RobotStatus.ENERJISIZ;
    }

    public void deliver() {
        status = RobotStatus.TESLIM;
    }

    public int get_id() { return id; }
    public Body get_body() { return body; }
    public int get_x() { return x; }
    public int get_y() { return y; }
    public Direction get_direction() { return direction; }
    public int get_energy() { return energy; }
    public RobotStatus get_status() { return status; }

    @Override
    public String toString() {
        return "ROBOT " + id + " " + body.get_name() + " KONUM " + x + " " + y
                + " YON " + direction.name() + " ENERJI " + energy + " DURUM " + status.name();
    }
}
