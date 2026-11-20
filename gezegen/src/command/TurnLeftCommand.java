package command;

import model.Robot;
import model.WorldMap;

public class TurnLeftCommand implements Command {
    @Override
    public void execute(Robot robot, WorldMap map) {
        robot.turn_left();
    }

    @Override
    public String get_text() {
        return "SOL";
    }
}
