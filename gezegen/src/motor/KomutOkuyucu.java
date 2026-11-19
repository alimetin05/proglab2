package motor;

import araclar.Sabitler;
import istisna.GecersizKomutException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import komut.*;

public class KomutOkuyucu {

    public static List<Komut> oku(String dosyaYolu) throws IOException, GecersizKomutException {
        List<Komut> komutlar = new ArrayList<>();

        try (BufferedReader okuyucu = new BufferedReader(new FileReader(dosyaYolu))) {
            String hamSatir;
            int satirNo = 0;

            while ((hamSatir = okuyucu.readLine()) != null) {
                satirNo++;
                int yorumIndeks = hamSatir.indexOf('#');
                String temizSatir = (yorumIndeks != -1) ? hamSatir.substring(0, yorumIndeks) : hamSatir;
                temizSatir = temizSatir.trim();

                if (temizSatir.isEmpty()) continue;

                String[] parcalar = temizSatir.split("\\s+");
                String komutAdi = parcalar[0];

                switch (komutAdi) {
                    case "ILERI":
                        if (parcalar.length != 2)
                            throw new GecersizKomutException(satirNo, "ILERI komutu tek bir adim parametresi almalidir.");
                        int adim;
                        try {
                            adim = Integer.parseInt(parcalar[1]);
                        } catch (NumberFormatException e) {
                            throw new GecersizKomutException(satirNo, "ILERI adim sayisi tam sayi olmalidir: " + parcalar[1]);
                        }
                        if (adim < Sabitler.MIN_ADIM || adim > Sabitler.MAX_ADIM)
                            throw new GecersizKomutException(satirNo, "ILERI adim sayisi 1 ile 99 arasinda olmalidir.");
                        komutlar.add(new IleriKomutu(adim));
                        break;

                    case "SAG":
                        if (parcalar.length != 1)
                            throw new GecersizKomutException(satirNo, "SAG komutu parametre almaz.");
                        komutlar.add(new SagKomutu());
                        break;

                    case "SOL":
                        if (parcalar.length != 1)
                            throw new GecersizKomutException(satirNo, "SOL komutu parametre almaz.");
                        komutlar.add(new SolKomutu());
                        break;

                    default:
                        throw new GecersizKomutException(satirNo, "Bilinmeyen komut: " + komutAdi);
                }
            }
        }
        return komutlar;
    }
}
