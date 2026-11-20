package command;

import model.Robot;
import model.WorldMap;

public interface Command {
    void execute(Robot robot, WorldMap map);
    String get_text();
}
