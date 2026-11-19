package model;

import java.util.Collections;
import java.util.List;

public class SimulasyonKaresi {
    private final int komutNo;
    private final int toplamKomut;
    private final String komutMetni;
    private final String aciklama;
    private final List<RobotAnlikDurum> robotDurumlari;

    public SimulasyonKaresi(int komutNo, int toplamKomut, String komutMetni,
                            String aciklama, List<RobotAnlikDurum> robotDurumlari) {
        this.komutNo = komutNo;
        this.toplamKomut = toplamKomut;
        this.komutMetni = komutMetni;
        this.aciklama = aciklama;
        this.robotDurumlari = Collections.unmodifiableList(robotDurumlari);
    }

    public int getKomutNo() { return komutNo; }
    public int getToplamKomut() { return toplamKomut; }
    public String getKomutMetni() { return komutMetni; }
    public String getAciklama() { return aciklama; }
    public List<RobotAnlikDurum> getRobotDurumlari() { return robotDurumlari; }
}
