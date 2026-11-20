package engine;

import command.*;
import exception.InvalidCommandException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import util.Constants;

public class CommandReader {

    public static List<Command> read(String file_name) throws IOException, InvalidCommandException {
        List<Command> commands = new ArrayList<>();
        int line_no = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(file_name))) {
            String line;
            while ((line = br.readLine()) != null) {
                line_no++;
                int comment_idx = line.indexOf('#');
                if (comment_idx != -1) {
                    line = line.substring(0, comment_idx);
                }
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split("\\s+");
                String cmd_name = parts[0];

                if (cmd_name.equals("ILERI")) {
                    if (parts.length != 2)
                        throw new InvalidCommandException(line_no, "ILERI tek sayi almali.");
                    int steps;
                    try {
                        steps = Integer.parseInt(parts[1]);
                    } catch (NumberFormatException e) {
                        throw new InvalidCommandException(line_no, "ILERI parametresi sayi olmali.");
                    }
                    if (steps < Constants.MIN_STEP || steps > Constants.MAX_STEP)
                        throw new InvalidCommandException(line_no, "Adim sayisi 1-99 arasi olmali.");
                    commands.add(new MoveForwardCommand(steps));

                } else if (cmd_name.equals("SAG")) {
                    if (parts.length != 1)
                        throw new InvalidCommandException(line_no, "SAG parametre almaz.");
                    commands.add(new TurnRightCommand());

                } else if (cmd_name.equals("SOL")) {
                    if (parts.length != 1)
                        throw new InvalidCommandException(line_no, "SOL parametre almaz.");
                    commands.add(new TurnLeftCommand());

                } else {
                    throw new InvalidCommandException(line_no, "Bilinmeyen komut: " + cmd_name);
                }
            }
        }
        return commands;
    }
}
