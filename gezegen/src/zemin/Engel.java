package zemin;

import model.Harita;
import model.Robot;

public class Engel extends Zemin {
    @Override
    public char getSembol() { return 'X'; }

    @Override
    public boolean inisYapilabilirMi() { return false; }

    @Override
    public boolean adimUygula(Robot robot, Harita harita, int hedefX, int hedefY) {
        return false;
    }
}
