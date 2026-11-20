package terrain;

import model.Robot;
import model.WorldMap;
import util.Constants;

public class FlatTerrain extends Terrain {
    @Override
    public char get_symbol() { return '.'; }

    @Override
    public boolean step_on(Robot robot, WorldMap map, int target_x, int target_y) {
        if (!spend_energy(robot, Constants.FLAT_COST)) {
            return false;
        }
        robot.set_position(target_x, target_y);
        return true;
    }
}
