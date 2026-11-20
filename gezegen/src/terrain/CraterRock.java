package terrain;

import model.Robot;
import model.WorldMap;
import util.Constants;

public class CraterRock extends Terrain {
    @Override
    public char get_symbol() { return 'K'; }

    @Override
    public boolean can_land() { return false; }

    @Override
    public boolean step_on(Robot robot, WorldMap map, int target_x, int target_y) {
        if (robot.get_body().can_jump()) {
            int land_x = target_x + robot.get_direction().get_dx();
            int land_y = target_y + robot.get_direction().get_dy();

            if (!map.is_inside(land_x, land_y) || map.is_occupied(land_x, land_y)) {
                return false;
            }
            Terrain land_terrain = map.get_terrain(land_x, land_y);
            if (!land_terrain.can_land()) {
                return false;
            }
            if (!spend_energy(robot, Constants.ROCK_JUMPER_COST)) {
                return false;
            }

            robot.set_position(land_x, land_y);
            if (land_terrain.is_delivery()) {
                robot.deliver();
                return false;
            }
            return true;
        }

        int cost = Constants.ROCK_COST;
        if (robot.get_body().can_fly()) {
            cost = Constants.ROCK_HOVER_COST;
        }

        if (!spend_energy(robot, cost)) {
            return false;
        }
        robot.set_position(target_x, target_y);
        return true;
    }
}
