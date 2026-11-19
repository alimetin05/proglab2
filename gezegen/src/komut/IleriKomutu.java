package komut;

import model.Harita;
import model.Robot;
import zemin.Zemin;

public class IleriKomutu implements Komut {
    private final int adimSayisi;

    public IleriKomutu(int adimSayisi) {
        this.adimSayisi = adimSayisi;
    }

    @Override
    public void uygula(Robot robot, Harita harita) {
        for (int i = 0; i < adimSayisi; i++) {
            if (!robot.hareketEdebilirMi()) break;

            int hedefX = robot.getX() + robot.getYon().getDx();
            int hedefY = robot.getY() + robot.getYon().getDy();

            if (!harita.sinirIcindeMi(hedefX, hedefY) || harita.hucreDoluMu(hedefX, hedefY)) {
                break;
            }

            Zemin hedefZemin = harita.zeminGetir(hedefX, hedefY);
            if (!hedefZemin.adimUygula(robot, harita, hedefX, hedefY)) {
                break;
            }
        }
    }

    @Override
    public String getMetin() {
        return "ILERI " + adimSayisi;
    }
}
