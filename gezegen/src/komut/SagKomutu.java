package komut;

import model.Harita;
import model.Robot;

public class SagKomutu implements Komut {
    @Override
    public void uygula(Robot robot, Harita harita) {
        robot.sagaDon();
    }

    @Override
    public String getMetin() {
        return "SAG";
    }
}
