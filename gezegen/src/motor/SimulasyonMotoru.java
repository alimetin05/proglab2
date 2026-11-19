package motor;

import java.util.ArrayList;
import java.util.List;
import komut.Komut;
import model.*;

public class SimulasyonMotoru {
    private final Harita harita;
    private final List<Komut> komutlar;
    private final List<SimulasyonKaresi> kareler = new ArrayList<>();

    public SimulasyonMotoru(Harita harita, List<Komut> komutlar) {
        this.harita = harita;
        this.komutlar = komutlar;
    }

    public void calistir() {
        kareler.clear();
        kareKaydet(0, "BASLANGIC", "Robotlar baslangic hucrelerinde doguya bakarak hazir.");

        for (int k = 0; k < komutlar.size(); k++) {
            Komut komut = komutlar.get(k);
            int komutNo = k + 1;

            for (Robot robot : harita.getRobotlar()) {
                if (robot.hareketEdebilirMi()) {
                    komut.uygula(robot, harita);
                    String durumMetni = switch (robot.getDurum()) {
                        case TESLIM -> "paketi teslim etti.";
                        case ENERJISIZ -> "enerjisi tukendi.";
                        case AKTIF -> "komutu uyguladi.";
                    };
                    String mesaj = String.format("Komut %d (%s), R%d %s: %s Konum (%d, %d), enerji %d",
                            komutNo, komut.getMetin(), robot.getId(), robot.getGovde().getTipAdi(),
                            durumMetni, robot.getX(), robot.getY(), robot.getEnerji());
                    kareKaydet(komutNo, komut.getMetin(), mesaj);
                }
            }
        }
    }

    private void kareKaydet(int komutNo, String komutMetni, String aciklama) {
        List<RobotAnlikDurum> anlikListe = new ArrayList<>();
        for (Robot r : harita.getRobotlar()) {
            anlikListe.add(new RobotAnlikDurum(r));
        }
        kareler.add(new SimulasyonKaresi(komutNo, komutlar.size(), komutMetni, aciklama, anlikListe));
    }

    public void sonucuYazdir() {
        int teslimSayisi = 0;
        int kalanEnerjiToplami = 0;

        for (Robot robot : harita.getRobotlar()) {
            System.out.println(robot);
            if (robot.getDurum() == RobotDurumu.TESLIM) {
                teslimSayisi++;
            }
            kalanEnerjiToplami += robot.getEnerji();
        }

        System.out.println("TESLIM " + teslimSayisi);
        System.out.println("KALAN_ENERJI " + kalanEnerjiToplami);
    }

    public Harita getHarita() { return harita; }
    public List<Komut> getKomutlar() { return komutlar; }
    public List<SimulasyonKaresi> getKareler() { return kareler; }
}
