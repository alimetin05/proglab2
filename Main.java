import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

class Constants {
    public static final int FLAT_COST = 1;
    public static final int DUST_COST = 2;
    public static final int DUST_HOVER_COST = 1;
    public static final int ROCK_COST = 3;
    public static final int ROCK_HOVER_COST = 1;
    public static final int ROCK_JUMPER_COST = 2;
    public static final int LAKE_COST = 1;
    public static final int ICE_COST = 2;
    public static final int ICE_HOVER_COST = 1;
    public static final int ICE_SLED_COST = 1;
    public static final int DELIVERY_COST = 1;
    public static final int LAVA_COST = 2;

    public static final int MIN_ROBOT_ID = 1;
    public static final int MAX_ROBOT_ID = 9;
    public static final int MIN_STEP = 1;
    public static final int MAX_STEP = 99;
}

class InvalidMapException extends Exception{
    public InvalidMapException(int line_no,String message){
        super("Harita Hatasi [Satir " + line_no + "]: "+ message);
    }
}


class InvalidCommandException extends Exception
{
    public InvalidCommandException(int line_no, String message) {
        super("Komut Hatasi [Satir "+ line_no + "]: " + message);
    }
}


abstract class Body {
    public abstract String get_name();

    public boolean can_fly(){ return false; }
    public boolean can_jump() {return false;}
    public boolean can_slide() {return false;}
    public boolean can_swim() {return false;}
}

class TrackedBody extends Body{
    @Override
    public String get_name(){
        return "PALETLI";
    }
}

class JumperBody extends Body{
    @Override
    public String get_name(){
        return "SICRAYAN";
    }


    @Override
    public boolean can_jump(){
        return true;
    }
}

class HoverBody extends Body{
    @Override
    public String get_name()
    {
        return "HAVALI";
    }
    @Override
    public boolean can_fly(){
        return true;
    }
}

class SledBody extends Body{
    @Override
    public String get_name(){
        return "KIZAKLI";
    }

    @Override
    public boolean can_slide(){
        return true;
    }

}

class SwimmerBody extends Body{
    @Override
    public String get_name(){
        return "YUZEN";
    }
    @Override
    public boolean can_swim(){
        return true;
    }
}


enum Direction {
    E(1,0),
    S(0, 1),
    W(-1, 0),
    N(0,-1);

    private final int dx;
    private final int dy;

    Direction(int dx,int dy){
        this.dx = dx;
        this.dy = dy;
    }

    public int get_dx() {return dx;}
    public int get_dy() {return dy;}

    public Direction turn_right(){
        Direction[] dirs = values();
        return dirs[(this.ordinal()+1) %4];
    }

    public Direction turn_left(){
        Direction[] dirs =values();

        return dirs[(this.ordinal()+3) %4];
    }
}

enum RobotStatus{
    AKTIF,
    TESLIM,
    ENERJISIZ
}

class Robot{
    private final int id;
    private final Body body;
    private int x;
    private int y;
    private Direction direction;
    private int energy;
    private RobotStatus status;

    public Robot(int id,Body body, int x,int y, int energy){
        this.id = id;
        this.body = body;
        this.x = x;
        this.y = y;
        this.direction = Direction.E;
        this.energy = energy;
        this.status = RobotStatus.AKTIF;
    }

    public boolean is_active() {
        return status == RobotStatus.AKTIF;
    }

    public boolean is_on_map(){
        return status == RobotStatus.AKTIF || status == RobotStatus.ENERJISIZ;
    }

    public boolean has_enough_energy(int amount){
        return energy >= amount;
    }

    public void reduce_energy(int amount) {
        energy -= amount;
    }


    public void set_position(int new_x, int new_y){
        x = new_x;
        y = new_y;
    }

    public void turn_right(){
        if(is_active()) {
            direction = direction.turn_right();
        }
    }

    public void turn_left(){
        if (is_active()){
            direction = direction.turn_left();
        }
    }

    public void set_out_of_energy(){
        status = RobotStatus.ENERJISIZ;
    }
    public void deliver(){
        status = RobotStatus.TESLIM;
    }

    public int get_id() {return id;}
    public Body get_body() {return body;}
    public int get_x() {return x;}
    public int get_y() {return y;}
    public Direction get_direction() {return direction;}
    public int get_energy() {return energy;}
    public RobotStatus get_status() {return status;}

    @Override
    public String toString()
    {
        return "ROBOT " + id + " " + body.get_name() + " KONUM " + x + " " + y + " YON " + direction.name() + " ENERJI "+ energy + " DURUM " + status.name();
    }
}


class WorldMap {
    private final int width;
    private final int height;
    private final Terrain[][] cells;
    private final List<Robot> robots;

    public WorldMap(int width,int height, Terrain[][] cells,List<Robot> robots) {
        this.width =width;
        this.height = height;
        this.cells = cells;
        this.robots = robots;
    }

    public boolean is_inside(int x,int y){
        return x >=0 && x < width && y >= 0 && y <height;
    }

    public boolean is_occupied(int x, int y){
        for(Robot r : robots){
            if(r.is_on_map() && r.get_x() == x && r.get_y() == y) {
                return true;
            }
        }
        return false;
    }

    public Terrain get_terrain(int x, int y){
        return cells[y][x];
    }

    public int get_width() {return width;}
    public int get_height() {return height;}
    public List<Robot> get_robots() {return robots;}
}

class RobotRecord{
    public int id;
    public String body_name;
    public int x;
    public int y;
    public Direction direction;
    public int energy;
    public RobotStatus status;

    public RobotRecord(Robot r){
        this.id= r.get_id();
        this.body_name = r.get_body().get_name();
        this.x = r.get_x();
        this.y = r.get_y();
        this.direction = r.get_direction();
        this.energy = r.get_energy();
        this.status = r.get_status();
    }
}

class Frame {
    public String info;
    public List<RobotRecord> records;

    public Frame(String info,List<RobotRecord> records){
        this.info = info;
        this.records = records;
    }
}

abstract class Terrain{
    public abstract char get_symbol();

    public boolean can_land(){ return true; }
    public boolean is_slippery() {return false;}
    public boolean is_delivery() {return false;}

    public abstract boolean step_on(Robot robot, WorldMap map, int target_x, int target_y);

    protected boolean spend_energy(Robot robot,int amount){
        if(!robot.has_enough_energy(amount)){
            robot.set_out_of_energy();
            return false;
        }
        robot.reduce_energy(amount);
        return true;
    }
}

class FlatTerrain extends Terrain{
    @Override
    public char get_symbol(){ return '.';}

    @Override
    public boolean step_on(Robot robot,WorldMap map, int target_x, int target_y){
        if (!spend_energy(robot,Constants.FLAT_COST)){
            return false;
        }
        robot.set_position(target_x,target_y);
        return true;
    }
}

class DustStorm extends Terrain{
    @Override
    public char get_symbol() {return 'T';}

    @Override
    public boolean step_on(Robot robot, WorldMap map,int target_x, int target_y){
        if(robot.get_body().can_fly()){
            spend_energy(robot, Constants.DUST_HOVER_COST);
            return false;
        }

        if(!spend_energy(robot,Constants.DUST_COST)){
            return false;
        }
        robot.set_position(target_x, target_y);
        return true;
    }
}

class CraterRock extends Terrain{
    @Override
    public char get_symbol() { return 'K';}
    @Override
    public boolean can_land(){ return false;}

    @Override
    public boolean step_on(Robot robot, WorldMap map, int target_x,int target_y)
    {
        if(robot.get_body().can_jump()){
            int land_x = target_x + robot.get_direction().get_dx();
            int land_y = target_y + robot.get_direction().get_dy();

            if(!map.is_inside(land_x, land_y) || map.is_occupied(land_x,land_y)){
                return false;
            }

            Terrain land_terrain = map.get_terrain(land_x, land_y);
            if (!land_terrain.can_land()){
                return false;
            }

            if(!spend_energy(robot, Constants.ROCK_JUMPER_COST)){
                return false;
            }

            robot.set_position(land_x,land_y);
            if(land_terrain.is_delivery()){
                robot.deliver();
                return false;
            }
            return true;
        }

        int cost= Constants.ROCK_COST;
        if(robot.get_body().can_fly()){
            cost =Constants.ROCK_HOVER_COST;
        }

        if (!spend_energy(robot,cost)){
            return false;
        }

        robot.set_position(target_x, target_y);
        return true;
    }
}

class MethaneLake extends Terrain {
    @Override
    public char get_symbol(){return '~';}

    @Override
    public boolean can_land() {return false;}

    @Override
    public boolean step_on(Robot robot,WorldMap map, int target_x, int target_y){
        if (!robot.get_body().can_fly() && !robot.get_body().can_swim()){
            return false;
        }

        if(!spend_energy(robot,Constants.LAKE_COST)){
            return false;
        }
        robot.set_position(target_x, target_y);
        return true;
    }
}

class IceCrust extends Terrain{
    @Override
    public char get_symbol() {return 'I';}

    @Override
    public boolean is_slippery(){ return true;}

    @Override
    public boolean step_on(Robot robot, WorldMap map,int target_x,int target_y){
        if (robot.get_body().can_slide()){
            if(!spend_energy(robot, Constants.ICE_SLED_COST)){
                return false;
            }

            robot.set_position(target_x,target_y);

            while (true){
                int next_x = robot.get_x() + robot.get_direction().get_dx();
                int next_y = robot.get_y() + robot.get_direction().get_dy();

                if (!map.is_inside(next_x,next_y) || map.is_occupied(next_x, next_y)){
                    return false;
                }

                if(!map.get_terrain(next_x,next_y).is_slippery()){
                    break;
                }
                robot.set_position(next_x, next_y);
            }
            return true;
        }

        int cost = Constants.ICE_COST;
        if(robot.get_body().can_fly()){
            cost = Constants.ICE_HOVER_COST;
        }

        if(!spend_energy(robot, cost)){
            return false;
        }
        robot.set_position(target_x, target_y);
        return true;
    }
}

class Obstacle extends Terrain {
    @Override
    public char get_symbol() {return 'X';}
    @Override
    public boolean can_land() {return false;}

    @Override
    public boolean step_on(Robot robot,WorldMap map, int target_x, int target_y){
        return false;
    }
}

class DeliveryRamp extends Terrain{
    @Override
    public char get_symbol() {return 'H';}

    @Override
    public boolean is_delivery() {return true;}

    @Override
    public boolean step_on(Robot robot, WorldMap map, int target_x,int target_y){
        if(!spend_energy(robot,Constants.DELIVERY_COST)){
            return false;
        }
        robot.set_position(target_x, target_y);
        robot.deliver();
        return false;
    }
}

class LavaTerrain extends Terrain{
    @Override
    public char get_symbol() {return 'L';}

    @Override
    public boolean can_land() {return false;}

    @Override
    public boolean step_on(Robot robot, WorldMap map,int target_x, int target_y){
        if(!robot.get_body().can_fly()){
            return false;
        }
        if (!spend_energy(robot, Constants.LAVA_COST)){
            return false;
        }

        robot.set_position(target_x,target_y);
        return true;
    }
}


interface Command{
    void execute(Robot robot,WorldMap map);
    String get_text();
}

class MoveForwardCommand implements Command{
    private final int step_count;

    public MoveForwardCommand(int step_count){
        this.step_count=step_count;
    }

    @Override
    public void execute(Robot robot, WorldMap map){
        for(int i=0; i<step_count; i++){
            if(!robot.is_active()){
                break;
            }

            int target_x = robot.get_x() + robot.get_direction().get_dx();
            int target_y = robot.get_y() + robot.get_direction().get_dy();

            if (!map.is_inside(target_x,target_y) || map.is_occupied(target_x, target_y)){
                break;
            }

            Terrain terrain = map.get_terrain(target_x, target_y);
            if(!terrain.step_on(robot,map, target_x, target_y)){
                break;
            }
        }
    }

    @Override
    public String get_text(){
        return "ILERI " + step_count;
    }
}

class TurnRightCommand implements Command{
    @Override
    public void execute(Robot robot,WorldMap map){
        robot.turn_right();
    }

    @Override
    public String get_text(){
        return "SAG";
    }
}

class TurnLeftCommand implements Command{
    @Override
    public void execute(Robot robot, WorldMap map){
        robot.turn_left();
    }

    @Override
    public String get_text(){
        return "SOL";
    }
}


class TerminalUI{
    private final WorldMap map;
    private final List<Frame> frames;

    public TerminalUI(WorldMap map,List<Frame> frames) {
        this.map = map;
        this.frames = frames;
    }

    public void start()
    {
        Scanner sc = new Scanner(System.in);
        int idx = 0;

        while(true){
            print_frame(idx);

            if(idx == frames.size()-1){
                System.out.println("\nSimulasyon bitti.");
                break;
            }

            System.out.print("\n[Enter] Ileri | [g] Geri | [s] Sona git: ");
            if (!sc.hasNextLine()){
                break;
            }
            String key = sc.nextLine().trim().toLowerCase();

            if(key.equals("g")){
                if(idx > 0) idx--;
            }else if (key.equals("s")) {
                break;
            } else{
                idx++;
            }
        }
    }

    private void print_frame(int idx){
        Frame frame = frames.get(idx);
        System.out.println("\n------------------------------------------");
        System.out.println("Adim "+ idx + "/" + (frames.size() -1) + " -> " +frame.info);
        System.out.println("------------------------------------------");

        for(int y = 0; y < map.get_height(); y++){
            for (int x = 0; x < map.get_width(); x++){
                char c = map.get_terrain(x,y).get_symbol();

                for(RobotRecord r : frame.records) {
                    if(r.status != RobotStatus.TESLIM && r.x==x && r.y == y){
                        c = (char)('0' + r.id);
                        break;
                    }
                }
                System.out.print(c +" ");
            }
            System.out.println();
        }

        System.out.println("------------------------------------------");
        for (RobotRecord r: frame.records){
            System.out.println("R" + r.id + " (" + r.body_name + ") Konum:(" + r.x + "," + r.y + ") "
                    +"Yon:" + r.direction.name() + " Enerji:" + r.energy + " Durum:" + r.status.name());
        }
    }
}

class MapReader {
    public static WorldMap read(String file_name) throws IOException, InvalidMapException{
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

        try(BufferedReader br = new BufferedReader(new FileReader(file_name))){
            String line;
            while((line = br.readLine()) != null){
                line_no++;
                String clean = line.trim();

                if(clean.isEmpty() || clean.startsWith("#")){
                    continue;
                }

                if(!map_started){
                    int comment_idx= clean.indexOf('#');
                    if (comment_idx != -1){
                        clean =clean.substring(0,comment_idx).trim();
                    }
                    if(clean.isEmpty()) continue;

                    String[] parts = clean.split("\\s+");
                    String keyword = parts[0];

                    if (keyword.equals("BOYUT")){
                        if(width != -1)
                            throw new InvalidMapException(line_no,"BOYUT birden fazla tanimlanmis.");
                        if (parts.length!= 3)
                            throw new InvalidMapException(line_no, "BOYUT formati hatali.");
                        try{
                            width = Integer.parseInt(parts[1]);
                            height = Integer.parseInt(parts[2]);
                        }catch(NumberFormatException e){
                            throw new InvalidMapException(line_no, "BOYUT sayisal olmali.");
                        }
                        if(width <= 0 || height<=0)
                            throw new InvalidMapException(line_no, "BOYUT pozitif olmali.");

                    } else if(keyword.equals("ENERJI")){
                        if(energy != -1)
                            throw new InvalidMapException(line_no, "ENERJI birden fazla tanimlanmis.");
                        if(parts.length !=2)
                            throw new InvalidMapException(line_no,"ENERJI formati hatali.");
                        try {
                            energy = Integer.parseInt(parts[1]);
                        } catch (NumberFormatException e){
                            throw new InvalidMapException(line_no, "ENERJI sayisal olmali.");
                        }
                        if (energy < 0)
                            throw new InvalidMapException(line_no, "ENERJI negatif olamaz.");

                    }else if (keyword.equals("ROBOT")){
                        if(parts.length != 3)
                            throw new InvalidMapException(line_no, "ROBOT formati hatali.");
                        int robot_id;
                        try{
                            robot_id = Integer.parseInt(parts[1]);
                        } catch(NumberFormatException e){
                            throw new InvalidMapException(line_no,"Robot numarasi sayi olmali.");
                        }
                        if (robot_id < Constants.MIN_ROBOT_ID || robot_id > Constants.MAX_ROBOT_ID)
                            throw new InvalidMapException(line_no, "Robot numarasi 1-9 arasi olmali.");
                        if(bodies.containsKey(robot_id))
                            throw new InvalidMapException(line_no,robot_id + " numarali robot tekrar tanimlanmis.");

                        bodies.put(robot_id, create_body(parts[2],line_no));

                    } else if(keyword.equals("HARITA")){
                        if(parts.length !=1)
                            throw new InvalidMapException(line_no, "HARITA satirinda fazla ifade var.");
                        if (width == -1 || energy == -1)
                            throw new InvalidMapException(line_no, "HARITA oncesi BOYUT ve ENERJI gerekli.");
                        if(bodies.isEmpty())
                            throw new InvalidMapException(line_no,"En az bir robot tanimlanmali.");

                        cells = new Terrain[height][width];
                        map_started = true;

                    }else {
                        throw new InvalidMapException(line_no, "Bilinmeyen ifade: " + keyword);
                    }

                }else {
                    if(map_row_count >= height)
                        throw new InvalidMapException(line_no, "Harita yuksekligi asildi.");
                    if (line.length() != width)
                        throw new InvalidMapException(line_no,"Satir genisligi " + width + " olmali.");

                    for(int x=0; x < width; x++) {
                        char ch= line.charAt(x);
                        if(ch >= '1' && ch <='9'){
                            int robot_id = ch - '0';
                            if(!bodies.containsKey(robot_id))
                                throw new InvalidMapException(line_no, "Tanimsiz robot numarasi: " + robot_id);
                            if (added_robots.contains(robot_id))
                                throw new InvalidMapException(line_no, "Haritada ikinci bir " + robot_id + " var.");

                            added_robots.add(robot_id);
                            robots.add(new Robot(robot_id,bodies.get(robot_id), x, map_row_count, energy));
                            cells[map_row_count][x]= new FlatTerrain();
                        } else{
                            cells[map_row_count][x] = create_terrain(ch, line_no);
                        }
                    }
                    map_row_count++;
                }
            }
        }

        if(!map_started || map_row_count < height)
            throw new InvalidMapException(line_no, "Harita satirlari eksik.");
        if (bodies.size()!= added_robots.size())
            throw new InvalidMapException(line_no,"Tanimlanan her robot haritada bulunmali.");

        robots.sort((a,b) -> a.get_id()- b.get_id());
        return new WorldMap(width,height, cells, robots);
    }

    private static Body create_body(String type,int line_no) throws InvalidMapException
    {
        switch(type){
            case "PALETLI": return new TrackedBody();
            case "SICRAYAN": return new JumperBody();
            case "HAVALI": return new HoverBody();
            case "KIZAKLI": return new SledBody();
            case "YUZEN": return new SwimmerBody();
            default:
                throw new InvalidMapException(line_no,"Gecersiz govde: " + type);
        }
    }

    private static Terrain create_terrain(char c, int line_no) throws InvalidMapException{
        switch (c) {
            case '.':return new FlatTerrain();
            case 'T': return new DustStorm();
            case 'K': return new CraterRock();
            case '~':  return new MethaneLake();
            case 'I': return new IceCrust();
            case 'X':return new Obstacle();
            case 'H': return new DeliveryRamp();
            case 'L': return new LavaTerrain();
            default:
                throw new InvalidMapException(line_no, "Gecersiz harita karakteri: " +c);
        }
    }
}

class CommandReader{
    public static List<Command> read(String file_name) throws IOException,InvalidCommandException{
        List<Command> commands = new ArrayList<>();
        int line_no = 0;

        try(BufferedReader br = new BufferedReader(new FileReader(file_name))){
            String line;
            while ((line = br.readLine())!= null){
                line_no++;
                int comment_idx = line.indexOf('#');
                if(comment_idx != -1){
                    line= line.substring(0,comment_idx);
                }
                line = line.trim();
                if(line.isEmpty()) continue;

                String[] parts = line.split("\\s+");
                String cmd_name = parts[0];

                if(cmd_name.equals("ILERI")){
                    if(parts.length != 2)
                        throw new InvalidCommandException(line_no, "ILERI tek sayi almali.");
                    int steps;
                    try {
                        steps= Integer.parseInt(parts[1]);
                    }catch (NumberFormatException e){
                        throw new InvalidCommandException(line_no,"ILERI parametresi sayi olmali.");
                    }
                    if(steps < Constants.MIN_STEP || steps> Constants.MAX_STEP)
                        throw new InvalidCommandException(line_no, "Adim sayisi 1-99 arasi olmali.");
                    commands.add(new MoveForwardCommand(steps));

                }else if (cmd_name.equals("SAG")){
                    if (parts.length != 1)
                        throw new InvalidCommandException(line_no, "SAG parametre almaz.");
                    commands.add(new TurnRightCommand());

                } else if(cmd_name.equals("SOL")){
                    if(parts.length != 1)
                        throw new InvalidCommandException(line_no,"SOL parametre almaz.");
                    commands.add(new TurnLeftCommand());

                }else{
                    throw new InvalidCommandException(line_no, "Bilinmeyen komut: "+ cmd_name);
                }
            }
        }
        return commands;
    }
}

class SimulationEngine {
    private final WorldMap map;
    private final List<Command> commands;
    private final List<Frame> frames = new ArrayList<>();

    public SimulationEngine(WorldMap map,List<Command> commands){
        this.map = map;
        this.commands = commands;
    }

    public void run(){
        frames.clear();
        add_frame("Baslangic durumu");

        for(int i=0;i < commands.size(); i++){
            Command cmd = commands.get(i);
            for (Robot robot: map.get_robots()){
                if(robot.is_active()) {
                    cmd.execute(robot,map);
                    add_frame("Komut " + (i+1) + " (" + cmd.get_text() + ") - R" +robot.get_id());
                }
            }
        }
    }

    private void add_frame(String info) {
        List<RobotRecord> list=new ArrayList<>();
        for(Robot r : map.get_robots()){
            list.add(new RobotRecord(r));
        }
        frames.add(new Frame(info,list));
    }

    public void print_result()
    {
        int delivered = 0;
        int remaining_energy = 0;

        for (Robot r : map.get_robots()){
            System.out.println(r);
            if(r.get_status() == RobotStatus.TESLIM){
                delivered++;
            }
            remaining_energy += r.get_energy();
        }

        System.out.println("TESLIM " + delivered);
        System.out.println("KALAN_ENERJI " + remaining_energy);
    }

    public List<Frame> get_frames(){
        return frames;
    }
}

public class Main{
    public static void main(String[] args) {
        if(args.length<2){
            System.err.println("Kullanim: java Main <harita.txt> <komutlar.txt>");
            return;
        }

        try{
            WorldMap map = MapReader.read(args[0]);
            List<Command> commands = CommandReader.read(args[1]);

            SimulationEngine engine = new SimulationEngine(map,commands);
            engine.run();

            boolean disable_tui = args.length >= 3 && args[2].equals("--notui");
            if(!disable_tui) {
                TerminalUI tui = new TerminalUI(map, engine.get_frames());
                tui.start();
                System.out.println("\n---SON CIKTI---");
            }

            engine.print_result();

        } catch(InvalidMapException | InvalidCommandException e){
            System.err.println(e.getMessage());
        }catch (IOException e) {
            System.err.println("Dosya okuma hatasi: "+ e.getMessage());
        }
    }
}
