package zemin;

import araclar.Sabitler;
import model.Harita;
import model.Robot;

public class BuzKabugu extends Zemin {
    @Override
    public char getSembol() { return 'I'; }

    @Override
    public boolean kayganMi() { return true; }

    @Override
    public boolean adimUygula(Robot robot, Harita harita, int hedefX, int hedefY) {
        if (robot.getGovde().kayabilirMi()) {
            if (!enerjiKontrolVeHarca(robot, Sabitler.MALIYET_BUZ_KIZAKLI)) return false;
            robot.konumGuncelle(hedefX, hedefY);

            while (true) {
                int sonrakiX = robot.getX() + robot.getYon().getDx();
                int sonrakiY = robot.getY() + robot.getYon().getDy();

                if (!harita.sinirIcindeMi(sonrakiX, sonrakiY) || harita.hucreDoluMu(sonrakiX, sonrakiY)) {
                    return false;
                }
                Zemin sonrakiZemin = harita.zeminGetir(sonrakiX, sonrakiY);
                if (!sonrakiZemin.kayganMi()) {
                    break;
                }
                robot.konumGuncelle(sonrakiX, sonrakiY);
            }
            return true;
        }

        int maliyet = robot.getGovde().ucabilirMi()
                ? Sabitler.MALIYET_BUZ_HAVALI
                : Sabitler.MALIYET_BUZ_DIGER;

        if (!enerjiKontrolVeHarca(robot, maliyet)) return false;
        robot.konumGuncelle(hedefX, hedefY);
        return true;
    }
}
