package zemin;

import araclar.Sabitler;
import model.Harita;
import model.Robot;

public class LavZemini extends Zemin {
    @Override
    public char getSembol() { return 'L'; }

    @Override
    public boolean inisYapilabilirMi() { return false; }

    @Override
    public boolean adimUygula(Robot robot, Harita harita, int hedefX, int hedefY) {
        if (!robot.getGovde().ucabilirMi()) {
            return false;
        }
        if (!enerjiKontrolVeHarca(robot, Sabitler.MALIYET_LAV)) return false;
        robot.konumGuncelle(hedefX, hedefY);
        return true;
    }
}
