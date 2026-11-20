package terrain;

import model.Robot;
import model.WorldMap;

public abstract class Terrain {
    public abstract char get_symbol();

    public boolean can_land() { return true; }
    public boolean is_slippery() { return false; }
    public boolean is_delivery() { return false; }

    public abstract boolean step_on(Robot robot, WorldMap map, int target_x, int target_y);

    protected boolean spend_energy(Robot robot, int amount) {
        if (!robot.has_enough_energy(amount)) {
            robot.set_out_of_energy();
            return false;
        }
        robot.reduce_energy(amount);
        return true;
    }
}
