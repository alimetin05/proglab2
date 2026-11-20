package terrain;

import model.Robot;
import model.WorldMap;
import util.Constants;

public class DustStorm extends Terrain {
    @Override
    public char get_symbol() { return 'T'; }

    @Override
    public boolean step_on(Robot robot, WorldMap map, int target_x, int target_y) {
        // Hover robot pays 1 energy but gets blown back and stays in place
        if (robot.get_body().can_fly()) {
            spend_energy(robot, Constants.DUST_HOVER_COST);
            return false;
        }
        if (!spend_energy(robot, Constants.DUST_COST)) {
            return false;
        }
        robot.set_position(target_x, target_y);
        return true;
    }
}
