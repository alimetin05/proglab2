package command;

import model.Robot;
import model.WorldMap;
import terrain.Terrain;

public class MoveForwardCommand implements Command {
    private final int step_count;

    public MoveForwardCommand(int step_count) {
        this.step_count = step_count;
    }

    @Override
    public void execute(Robot robot, WorldMap map) {
        for (int i = 0; i < step_count; i++) {
            if (!robot.is_active()) {
                break;
            }

            int target_x = robot.get_x() + robot.get_direction().get_dx();
            int target_y = robot.get_y() + robot.get_direction().get_dy();

            if (!map.is_inside(target_x, target_y) || map.is_occupied(target_x, target_y)) {
                break;
            }

            Terrain terrain = map.get_terrain(target_x, target_y);
            if (!terrain.step_on(robot, map, target_x, target_y)) {
                break;
            }
        }
    }

    @Override
    public String get_text() {
        return "ILERI " + step_count;
    }
}
