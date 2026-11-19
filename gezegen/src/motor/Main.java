package motor;

import arayuz.SimulasyonPenceresi;
import istisna.GecersizHaritaException;
import istisna.GecersizKomutException;
import java.io.IOException;
import java.util.List;
import javax.swing.SwingUtilities;
import komut.Komut;
import model.Harita;

public class Main {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("Kullanim: java -cp out motor.Main <harita.txt> <komutlar.txt> [--nogui]");
            return;
        }

        try {
            Harita harita = HaritaOkuyucu.oku(args[0]);
            List<Komut> komutlar = KomutOkuyucu.oku(args[1]);

            SimulasyonMotoru motor = new SimulasyonMotoru(harita, komutlar);
            motor.calistir();
            motor.sonucuYazdir();

            boolean noGui = args.length >= 3 && "--nogui".equalsIgnoreCase(args[2]);
            if (!noGui) {
                SwingUtilities.invokeLater(() -> {
                    SimulasyonPenceresi pencere = new SimulasyonPenceresi(harita, komutlar, motor.getKareler());
                    pencere.setVisible(true);
                });
            }

        } catch (GecersizHaritaException | GecersizKomutException e) {
            System.err.println(e.getMessage());
        } catch (IOException e) {
            System.err.println("Dosya okuma hatasi: " + e.getMessage());
        }
    }
}
