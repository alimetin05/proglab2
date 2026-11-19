package zemin;

import araclar.Sabitler;
import model.Harita;
import model.Robot;

public class KraterliKaya extends Zemin {
    @Override
    public char getSembol() { return 'K'; }

    @Override
    public boolean inisYapilabilirMi() { return false; }

    @Override
    public boolean adimUygula(Robot robot, Harita harita, int hedefX, int hedefY) {
        if (robot.getGovde().atlayabilirMi()) {
            int inisX = hedefX + robot.getYon().getDx();
            int inisY = hedefY + robot.getYon().getDy();

            if (!harita.sinirIcindeMi(inisX, inisY) || harita.hucreDoluMu(inisX, inisY)) {
                return false;
            }
            Zemin inisZemini = harita.zeminGetir(inisX, inisY);
            if (!inisZemini.inisYapilabilirMi()) {
                return false;
            }

            if (!enerjiKontrolVeHarca(robot, Sabitler.MALIYET_KAYA_SICRAYAN)) return false;
            robot.konumGuncelle(inisX, inisY);

            if (inisZemini.teslimNoktasiMi()) {
                robot.paketiTeslimEt();
                return false;
            }
            return true;
        }

        int maliyet = robot.getGovde().ucabilirMi()
                ? Sabitler.MALIYET_KAYA_HAVALI
                : Sabitler.MALIYET_KAYA_DIGER;

        if (!enerjiKontrolVeHarca(robot, maliyet)) return false;
        robot.konumGuncelle(hedefX, hedefY);
        return true;
    }
}
