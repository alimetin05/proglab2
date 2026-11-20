package terrain;

import model.Robot;
import model.WorldMap;
import util.Constants;

public class DeliveryRamp extends Terrain {
    @Override
    public char get_symbol() { return 'H'; }

    @Override
    public boolean is_delivery() { return true; }

    @Override
    public boolean step_on(Robot robot, WorldMap map, int target_x, int target_y) {
        if (!spend_energy(robot, Constants.DELIVERY_COST)) {
            return false;
        }
        robot.set_position(target_x, target_y);
        robot.deliver();
        return false;
    }
}
