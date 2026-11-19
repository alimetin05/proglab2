package zemin;

import araclar.Sabitler;
import model.Harita;
import model.Robot;

public class TozFirtinasi extends Zemin {
    @Override
    public char getSembol() { return 'T'; }

    @Override
    public boolean adimUygula(Robot robot, Harita harita, int hedefX, int hedefY) {
        if (robot.getGovde().ucabilirMi()) {
            enerjiKontrolVeHarca(robot, Sabitler.MALIYET_TOZ_HAVALI);
            return false;
        }
        if (!enerjiKontrolVeHarca(robot, Sabitler.MALIYET_TOZ_DIGER)) return false;
        robot.konumGuncelle(hedefX, hedefY);
        return true;
    }
}
