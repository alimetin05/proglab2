package komut;

import model.Harita;
import model.Robot;

public class SolKomutu implements Komut {
    @Override
    public void uygula(Robot robot, Harita harita) {
        robot.solaDon();
    }

    @Override
    public String getMetin() {
        return "SOL";
    }
}
