package ui;

import java.util.List;
import java.util.Scanner;
import model.*;

public class TerminalUI {
    private final WorldMap map;
    private final List<Frame> frames;

    public TerminalUI(WorldMap map, List<Frame> frames) {
        this.map = map;
        this.frames = frames;
    }

    public void start() {
        Scanner sc = new Scanner(System.in);
        int idx = 0;

        while (true) {
            print_frame(idx);

            if (idx == frames.size() - 1) {
                System.out.println("\nSimulasyon bitti.");
                break;
            }

            System.out.print("\n[Enter] Ileri | [g] Geri | [s] Sona git: ");
            if (!sc.hasNextLine()) {
                break;
            }
            String key = sc.nextLine().trim().toLowerCase();

            if (key.equals("g")) {
                if (idx > 0) idx--;
            } else if (key.equals("s")) {
                break;
            } else {
                idx++;
            }
        }
    }

    private void print_frame(int idx) {
        Frame frame = frames.get(idx);
        System.out.println("\n------------------------------------------");
        System.out.println("Adim " + idx + "/" + (frames.size() - 1) + " -> " + frame.info);
        System.out.println("------------------------------------------");

        for (int y = 0; y < map.get_height(); y++) {
            for (int x = 0; x < map.get_width(); x++) {
                char c = map.get_terrain(x, y).get_symbol();

                for (RobotRecord r : frame.records) {
                    if (r.status != RobotStatus.TESLIM && r.x == x && r.y == y) {
                        c = (char) ('0' + r.id);
                        break;
                    }
                }
                System.out.print(c + " ");
            }
            System.out.println();
        }

        System.out.println("------------------------------------------");
        for (RobotRecord r : frame.records) {
            System.out.println("R" + r.id + " (" + r.body_name + ") Konum:(" + r.x + "," + r.y + ") "
                    + "Yon:" + r.direction.name() + " Enerji:" + r.energy + " Durum:" + r.status.name());
        }
    }
}
