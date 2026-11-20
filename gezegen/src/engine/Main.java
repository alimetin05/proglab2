package engine;

import command.Command;
import exception.InvalidCommandException;
import exception.InvalidMapException;
import java.io.IOException;
import java.util.List;
import model.WorldMap;
import ui.TerminalUI;

public class Main {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("Kullanim: java engine.Main <harita.txt> <komutlar.txt>");
            return;
        }

        try {
            WorldMap map = MapReader.read(args[0]);
            List<Command> commands = CommandReader.read(args[1]);

            SimulationEngine engine = new SimulationEngine(map, commands);
            engine.run();

            boolean disable_tui = args.length >= 3 && args[2].equals("--notui");
            if (!disable_tui) {
                TerminalUI tui = new TerminalUI(map, engine.get_frames());
                tui.start();
                System.out.println("\n=== KESIN CIKTI ===");
            }

            engine.print_result();

        } catch (InvalidMapException | InvalidCommandException e) {
            System.err.println(e.getMessage());
        } catch (IOException e) {
            System.err.println("Dosya okuma hatasi: " + e.getMessage());
        }
    }
}
