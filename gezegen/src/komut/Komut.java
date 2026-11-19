package komut;

import model.Harita;
import model.Robot;

public interface Komut {
    void uygula(Robot robot, Harita harita);
    String getMetin();
}
