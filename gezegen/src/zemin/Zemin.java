package zemin;

import model.Harita;
import model.Robot;

public abstract class Zemin {
    public abstract char getSembol();
    public boolean inisYapilabilirMi() { return true; }
    public boolean kayganMi() { return false; }
    public boolean teslimNoktasiMi() { return false; }

    public abstract boolean adimUygula(Robot robot, Harita harita, int hedefX, int hedefY);

    protected boolean enerjiKontrolVeHarca(Robot robot, int maliyet) {
        if (!robot.enerjiYeterliMi(maliyet)) {
            robot.enerjisizYap();
            return false;
        }
        robot.enerjiHarca(maliyet);
        return true;
    }
}
