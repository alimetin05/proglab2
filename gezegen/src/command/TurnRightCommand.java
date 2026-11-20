package command;

import model.Robot;
import model.WorldMap;

public class TurnRightCommand implements Command {
    @Override
    public void execute(Robot robot, WorldMap map) {
        robot.turn_right();
    }

    @Override
    public String get_text() {
        return "SAG";
    }
}
