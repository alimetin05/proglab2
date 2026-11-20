package terrain;

import model.Robot;
import model.WorldMap;

public class Obstacle extends Terrain {
    @Override
    public char get_symbol() { return 'X'; }

    @Override
    public boolean can_land() { return false; }

    @Override
    public boolean step_on(Robot robot, WorldMap map, int target_x, int target_y) {
        return false;
    }
}
