package zemin;

import araclar.Sabitler;
import model.Harita;
import model.Robot;

public class MetanGolu extends Zemin {
    @Override
    public char getSembol() { return '~'; }

    @Override
    public boolean inisYapilabilirMi() { return false; }

    @Override
    public boolean adimUygula(Robot robot, Harita harita, int hedefX, int hedefY) {
        if (!robot.getGovde().ucabilirMi() && !robot.getGovde().yuzebilirMi()) {
            return false;
        }
        if (!enerjiKontrolVeHarca(robot, Sabitler.MALIYET_GOL)) return false;
        robot.konumGuncelle(hedefX, hedefY);
        return true;
    }
}
