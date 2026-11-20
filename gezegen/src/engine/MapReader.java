package engine;

import body.*;
import exception.InvalidMapException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import model.Robot;
import model.WorldMap;
import terrain.*;
import util.Constants;

public class MapReader {

    public static WorldMap read(String file_name) throws IOException, InvalidMapException {
        int width = -1;
        int height = -1;
        int energy = -1;

        Map<Integer, Body> bodies = new HashMap<>();
        List<Robot> robots = new ArrayList<>();
        Set<Integer> added_robots = new HashSet<>();

        Terrain[][] cells = null;
        boolean map_started = false;
        int map_row_count = 0;
        int line_no = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(file_name))) {
            String line;
            while ((line = br.readLine()) != null) {
                line_no++;
                String clean = line.trim();

                if (clean.isEmpty() || clean.startsWith("#")) {
                    continue;
                }

                if (!map_started) {
                    int comment_idx = clean.indexOf('#');
                    if (comment_idx != -1) {
                        clean = clean.substring(0, comment_idx).trim();
                    }
                    if (clean.isEmpty()) continue;

                    String[] parts = clean.split("\\s+");
                    String keyword = parts[0];

                    if (keyword.equals("BOYUT")) {
                        if (width != -1)
                            throw new InvalidMapException(line_no, "BOYUT birden fazla tanimlanmis.");
                        if (parts.length != 3)
                            throw new InvalidMapException(line_no, "BOYUT formati hatali.");
                        try {
                            width = Integer.parseInt(parts[1]);
                            height = Integer.parseInt(parts[2]);
                        } catch (NumberFormatException e) {
                            throw new InvalidMapException(line_no, "BOYUT sayisal olmali.");
                        }
                        if (width <= 0 || height <= 0)
                            throw new InvalidMapException(line_no, "BOYUT pozitif olmali.");

                    } else if (keyword.equals("ENERJI")) {
                        if (energy != -1)
                            throw new InvalidMapException(line_no, "ENERJI birden fazla tanimlanmis.");
                        if (parts.length != 2)
                            throw new InvalidMapException(line_no, "ENERJI formati hatali.");
                        try {
                            energy = Integer.parseInt(parts[1]);
                        } catch (NumberFormatException e) {
                            throw new InvalidMapException(line_no, "ENERJI sayisal olmali.");
                        }
                        if (energy < 0)
                            throw new InvalidMapException(line_no, "ENERJI negatif olamaz.");

                    } else if (keyword.equals("ROBOT")) {
                        if (parts.length != 3)
                            throw new InvalidMapException(line_no, "ROBOT formati hatali.");
                        int robot_id;
                        try {
                            robot_id = Integer.parseInt(parts[1]);
                        } catch (NumberFormatException e) {
                            throw new InvalidMapException(line_no, "Robot numarasi sayi olmali.");
                        }
                        if (robot_id < Constants.MIN_ROBOT_ID || robot_id > Constants.MAX_ROBOT_ID)
                            throw new InvalidMapException(line_no, "Robot numarasi 1-9 arasi olmali.");
                        if (bodies.containsKey(robot_id))
                            throw new InvalidMapException(line_no, robot_id + " numarali robot tekrar tanimlanmis.");

                        bodies.put(robot_id, create_body(parts[2], line_no));

                    } else if (keyword.equals("HARITA")) {
                        if (parts.length != 1)
                            throw new InvalidMapException(line_no, "HARITA satirinda fazla ifade var.");
                        if (width == -1 || energy == -1)
                            throw new InvalidMapException(line_no, "HARITA oncesi BOYUT ve ENERJI gerekli.");
                        if (bodies.isEmpty())
                            throw new InvalidMapException(line_no, "En az bir robot tanimlanmali.");

                        cells = new Terrain[height][width];
                        map_started = true;

                    } else {
                        throw new InvalidMapException(line_no, "Bilinmeyen ifade: " + keyword);
                    }

                } else {
                    if (map_row_count >= height)
                        throw new InvalidMapException(line_no, "Harita yuksekligi asildi.");
                    if (line.length() != width)
                        throw new InvalidMapException(line_no, "Satir genisligi " + width + " olmali.");

                    for (int x = 0; x < width; x++) {
                        char ch = line.charAt(x);
                        if (ch >= '1' && ch <= '9') {
                            int robot_id = ch - '0';
                            if (!bodies.containsKey(robot_id))
                                throw new InvalidMapException(line_no, "Tanimsiz robot numarasi: " + robot_id);
                            if (added_robots.contains(robot_id))
                                throw new InvalidMapException(line_no, "Haritada ikinci bir " + robot_id + " var.");

                            added_robots.add(robot_id);
                            robots.add(new Robot(robot_id, bodies.get(robot_id), x, map_row_count, energy));
                            cells[map_row_count][x] = new FlatTerrain();
                        } else {
                            cells[map_row_count][x] = create_terrain(ch, line_no);
                        }
                    }
                    map_row_count++;
                }
            }
        }

        if (!map_started || map_row_count < height)
            throw new InvalidMapException(line_no, "Harita satirlari eksik.");
        if (bodies.size() != added_robots.size())
            throw new InvalidMapException(line_no, "Tanimlanan her robot haritada bulunmali.");

        robots.sort((a, b) -> a.get_id() - b.get_id());
        return new WorldMap(width, height, cells, robots);
    }

    private static Body create_body(String type, int line_no) throws InvalidMapException {
        switch (type) {
            case "PALETLI":  return new TrackedBody();
            case "SICRAYAN": return new JumperBody();
            case "HAVALI":   return new HoverBody();
            case "KIZAKLI":  return new SledBody();
            case "YUZEN":    return new SwimmerBody();
            default:
                throw new InvalidMapException(line_no, "Gecersiz govde: " + type);
        }
    }

    private static Terrain create_terrain(char c, int line_no) throws InvalidMapException {
        switch (c) {
            case '.': return new FlatTerrain();
            case 'T': return new DustStorm();
            case 'K': return new CraterRock();
            case '~': return new MethaneLake();
            case 'I': return new IceCrust();
            case 'X': return new Obstacle();
            case 'H': return new DeliveryRamp();
            case 'L': return new LavaTerrain();
            default:
                throw new InvalidMapException(line_no, "Gecersiz harita karakteri: " + c);
        }
    }
}
