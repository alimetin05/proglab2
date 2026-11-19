package zemin;

import araclar.Sabitler;
import model.Harita;
import model.Robot;

public class DuzZemin extends Zemin {
    @Override
    public char getSembol() { return '.'; }

    @Override
    public boolean adimUygula(Robot robot, Harita harita, int hedefX, int hedefY) {
        if (!enerjiKontrolVeHarca(robot, Sabitler.MALIYET_DUZ)) return false;
        robot.konumGuncelle(hedefX, hedefY);
        return true;
    }
}
