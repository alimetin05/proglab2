package zemin;

import araclar.Sabitler;
import model.Harita;
import model.Robot;

public class TeslimRampasi extends Zemin {
    @Override
    public char getSembol() { return 'H'; }

    @Override
    public boolean teslimNoktasiMi() { return true; }

    @Override
    public boolean adimUygula(Robot robot, Harita harita, int hedefX, int hedefY) {
        if (!enerjiKontrolVeHarca(robot, Sabitler.MALIYET_TESLIM)) return false;
        robot.konumGuncelle(hedefX, hedefY);
        robot.paketiTeslimEt();
        return false;
    }
}
