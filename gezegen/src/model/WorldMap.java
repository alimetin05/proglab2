package model;

import java.util.List;
import terrain.Terrain;

public class WorldMap {
    private final int width;
    private final int height;
    private final Terrain[][] cells;
    private final List<Robot> robots;

    public WorldMap(int width, int height, Terrain[][] cells, List<Robot> robots) {
        this.width = width;
        this.height = height;
        this.cells = cells;
        this.robots = robots;
    }

    public boolean is_inside(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    public boolean is_occupied(int x, int y) {
        for (Robot r : robots) {
            if (r.is_on_map() && r.get_x() == x && r.get_y() == y) {
                return true;
            }
        }
        return false;
    }

    public Terrain get_terrain(int x, int y) {
        return cells[y][x];
    }

    public int get_width() { return width; }
    public int get_height() { return height; }
    public List<Robot> get_robots() { return robots; }
}
