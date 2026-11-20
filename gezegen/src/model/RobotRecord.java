package model;

public class RobotRecord {
    public int id;
    public String body_name;
    public int x;
    public int y;
    public Direction direction;
    public int energy;
    public RobotStatus status;

    public RobotRecord(Robot r) {
        this.id = r.get_id();
        this.body_name = r.get_body().get_name();
        this.x = r.get_x();
        this.y = r.get_y();
        this.direction = r.get_direction();
        this.energy = r.get_energy();
        this.status = r.get_status();
    }
}
