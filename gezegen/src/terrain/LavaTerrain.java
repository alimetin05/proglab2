package terrain;

import model.Robot;
import model.WorldMap;
import util.Constants;

public class LavaTerrain extends Terrain {
    @Override
    public char get_symbol() { return 'L'; }

    @Override
    public boolean can_land() { return false; }

    @Override
    public boolean step_on(Robot robot, WorldMap map, int target_x, int target_y) {
        if (!robot.get_body().can_fly()) {
            return false;
        }
        if (!spend_energy(robot, Constants.LAVA_COST)) {
            return false;
        }
        robot.set_position(target_x, target_y);
        return true;
    }
}
