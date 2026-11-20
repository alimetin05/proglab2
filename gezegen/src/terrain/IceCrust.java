package terrain;

import model.Robot;
import model.WorldMap;
import util.Constants;

public class IceCrust extends Terrain {
    @Override
    public char get_symbol() { return 'I'; }

    @Override
    public boolean is_slippery() { return true; }

    @Override
    public boolean step_on(Robot robot, WorldMap map, int target_x, int target_y) {
        if (robot.get_body().can_slide()) {
            if (!spend_energy(robot, Constants.ICE_SLED_COST)) {
                return false;
            }
            robot.set_position(target_x, target_y);

            // Slide forward until ice ends or an obstacle/robot blocks the path
            while (true) {
                int next_x = robot.get_x() + robot.get_direction().get_dx();
                int next_y = robot.get_y() + robot.get_direction().get_dy();

                if (!map.is_inside(next_x, next_y) || map.is_occupied(next_x, next_y)) {
                    return false;
                }
                if (!map.get_terrain(next_x, next_y).is_slippery()) {
                    break;
                }
                robot.set_position(next_x, next_y);
            }
            return true;
        }

        int cost = Constants.ICE_COST;
        if (robot.get_body().can_fly()) {
            cost = Constants.ICE_HOVER_COST;
        }

        if (!spend_energy(robot, cost)) {
            return false;
        }
        robot.set_position(target_x, target_y);
        return true;
    }
}
