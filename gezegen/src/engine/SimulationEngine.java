package engine;

import command.Command;
import java.util.ArrayList;
import java.util.List;
import model.*;

public class SimulationEngine {
    private final WorldMap map;
    private final List<Command> commands;
    private final List<Frame> frames = new ArrayList<>();

    public SimulationEngine(WorldMap map, List<Command> commands) {
        this.map = map;
        this.commands = commands;
    }

    public void run() {
        frames.clear();
        add_frame("Baslangic durumu");

        for (int i = 0; i < commands.size(); i++) {
            Command cmd = commands.get(i);
            for (Robot robot : map.get_robots()) {
                if (robot.is_active()) {
                    cmd.execute(robot, map);
                    add_frame("Komut " + (i + 1) + " (" + cmd.get_text() + ") - R" + robot.get_id());
                }
            }
        }
    }

    private void add_frame(String info) {
        List<RobotRecord> list = new ArrayList<>();
        for (Robot r : map.get_robots()) {
            list.add(new RobotRecord(r));
        }
        frames.add(new Frame(info, list));
    }

    public void print_result() {
        int delivered = 0;
        int remaining_energy = 0;

        for (Robot r : map.get_robots()) {
            System.out.println(r);
            if (r.get_status() == RobotStatus.TESLIM) {
                delivered++;
            }
            remaining_energy += r.get_energy();
        }

        System.out.println("TESLIM " + delivered);
        System.out.println("KALAN_ENERJI " + remaining_energy);
    }

    public List<Frame> get_frames() {
        return frames;
    }
}
