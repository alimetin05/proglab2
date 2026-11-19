package motor;

import araclar.Sabitler;
import govde.*;
import istisna.GecersizHaritaException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.util.function.Supplier;
import model.Harita;
import model.Robot;
import zemin.*;

public class HaritaOkuyucu {

    private static final Map<String, Supplier<Govde>> GOVDE_KAYITLARI = Map.of(
        "PALETLI",  PaletliGovde::new,
        "SICRAYAN", SicrayanGovde::new,
        "HAVALI",   HavaliGovde::new,
        "KIZAKLI",  KizakliGovde::new,
        "YUZEN",    YuzenGovde::new
    );

    private static final Map<Character, Supplier<Zemin>> ZEMIN_KAYITLARI = Map.of(
        '.', DuzZemin::new,
        'T', TozFirtinasi::new,
        'K', KraterliKaya::new,
        '~', MetanGolu::new,
        'I', BuzKabugu::new,
        'X', Engel::new,
        'H', TeslimRampasi::new,
        'L', LavZemini::new
    );

    public static Harita oku(String dosyaYolu) throws IOException, GecersizHaritaException {
        Integer genislik = null;
        Integer yukseklik = null;
        Integer baslangicEnerji = null;
        Map<Integer, Govde> tanimliGovdeler = new HashMap<>();
        List<Robot> robotlar = new ArrayList<>();
        Set<Integer> haritayaYerlesenRobotlar = new HashSet<>();

        Zemin[][] izgaralar = null;
        boolean haritaBolumuBasladi = false;
        int okunanHaritaSatiri = 0;

        try (BufferedReader okuyucu = new BufferedReader(new FileReader(dosyaYolu))) {
            String hamSatir;
            int satirNo = 0;

            while ((hamSatir = okuyucu.readLine()) != null) {
                satirNo++;
                String trimSatir = hamSatir.trim();

                if (trimSatir.isEmpty() || trimSatir.startsWith("#")) {
                    continue;
                }

                if (!haritaBolumuBasladi) {
                    int yorumIndeks = trimSatir.indexOf('#');
                    String temizBaslik = (yorumIndeks != -1) ? trimSatir.substring(0, yorumIndeks).trim() : trimSatir;
                    if (temizBaslik.isEmpty()) continue;

                    String[] parcalar = temizBaslik.split("\\s+");
                    String anahtar = parcalar[0];

                    switch (anahtar) {
                        case "BOYUT":
                            if (genislik != null)
                                throw new GecersizHaritaException(satirNo, "BOYUT birden fazla kez tanimlanamaz.");
                            if (parcalar.length != 3)
                                throw new GecersizHaritaException(satirNo, "BOYUT formati 'BOYUT g y' olmalidir.");
                            try {
                                genislik = Integer.parseInt(parcalar[1]);
                                yukseklik = Integer.parseInt(parcalar[2]);
                            } catch (NumberFormatException e) {
                                throw new GecersizHaritaException(satirNo, "BOYUT degerleri tam sayi olmalidir.");
                            }
                            if (genislik <= 0 || yukseklik <= 0)
                                throw new GecersizHaritaException(satirNo, "Harita boyutlari pozitif olmalidir.");
                            break;

                        case "ENERJI":
                            if (baslangicEnerji != null)
                                throw new GecersizHaritaException(satirNo, "ENERJI birden fazla kez tanimlanamaz.");
                            if (parcalar.length != 2)
                                throw new GecersizHaritaException(satirNo, "ENERJI formati 'ENERJI e' olmalidir.");
                            try {
                                baslangicEnerji = Integer.parseInt(parcalar[1]);
                            } catch (NumberFormatException e) {
                                throw new GecersizHaritaException(satirNo, "ENERJI degeri tam sayi olmalidir.");
                            }
                            if (baslangicEnerji < 0)
                                throw new GecersizHaritaException(satirNo, "ENERJI negatif olamaz.");
                            break;

                        case "ROBOT":
                            if (parcalar.length != 3)
                                throw new GecersizHaritaException(satirNo, "ROBOT formati 'ROBOT n GOVDE' olmalidir.");
                            int robotId;
                            try {
                                robotId = Integer.parseInt(parcalar[1]);
                            } catch (NumberFormatException e) {
                                throw new GecersizHaritaException(satirNo, "Robot numarasi tam sayi olmalidir.");
                            }
                            if (robotId < Sabitler.MIN_ROBOT_ID || robotId > Sabitler.MAX_ROBOT_ID)
                                throw new GecersizHaritaException(satirNo, "Robot numarasi 1-9 arasinda olmalidir.");
                            if (tanimliGovdeler.containsKey(robotId))
                                throw new GecersizHaritaException(satirNo, robotId + " numarali robot zaten tanimlanmis.");

                            Supplier<Govde> govdeUretici = GOVDE_KAYITLARI.get(parcalar[2]);
                            if (govdeUretici == null)
                                throw new GecersizHaritaException(satirNo, "Gecersiz govde turu: " + parcalar[2]);
                            tanimliGovdeler.put(robotId, govdeUretici.get());
                            break;

                        case "HARITA":
                            if (parcalar.length != 1)
                                throw new GecersizHaritaException(satirNo, "HARITA satirinda baska ifade olmamalidir.");
                            if (genislik == null || baslangicEnerji == null)
                                throw new GecersizHaritaException(satirNo, "HARITA oncesinde BOYUT ve ENERJI tanimlanmalidir.");
                            if (tanimliGovdeler.isEmpty())
                                throw new GecersizHaritaException(satirNo, "HARITA oncesinde en az bir ROBOT tanimlanmalidir.");
                            izgaralar = new Zemin[yukseklik][genislik];
                            haritaBolumuBasladi = true;
                            break;

                        default:
                            throw new GecersizHaritaException(satirNo, "Bilinmeyen baslik ifadesi: " + anahtar);
                    }
                } else {
                    if (okunanHaritaSatiri >= yukseklik)
                        throw new GecersizHaritaException(satirNo, "Belirtilen yukseklikten (" + yukseklik + ") fazla harita satiri var.");
                    if (hamSatir.length() != genislik)
                        throw new GecersizHaritaException(satirNo, "Satir uzunlugu " + genislik + " karakter olmalidir (bulunan: " + hamSatir.length() + ").");

                    for (int x = 0; x < genislik; x++) {
                        char c = hamSatir.charAt(x);
                        if (c >= '1' && c <= '9') {
                            int robotId = c - '0';
                            if (!tanimliGovdeler.containsKey(robotId))
                                throw new GecersizHaritaException(satirNo, "Haritadaki " + robotId + " numarali robot ust kisimda tanimlanmamis.");
                            if (haritayaYerlesenRobotlar.contains(robotId))
                                throw new GecersizHaritaException(satirNo, "Haritada ikinci bir '" + robotId + "' karakteri bulundu.");
                            haritayaYerlesenRobotlar.add(robotId);
                            robotlar.add(new Robot(robotId, tanimliGovdeler.get(robotId), x, okunanHaritaSatiri, baslangicEnerji));
                            izgaralar[okunanHaritaSatiri][x] = new DuzZemin();
                        } else {
                            Supplier<Zemin> zeminUretici = ZEMIN_KAYITLARI.get(c);
                            if (zeminUretici == null)
                                throw new GecersizHaritaException(satirNo, "Harita disi gecersiz karakter: '" + c + "'");
                            izgaralar[okunanHaritaSatiri][x] = zeminUretici.get();
                        }
                    }
                    okunanHaritaSatiri++;
                }
            }

            if (!haritaBolumuBasladi || okunanHaritaSatiri < yukseklik)
                throw new GecersizHaritaException(satirNo, "Harita satirlari eksik (beklenen: " + yukseklik + ", okunan: " + okunanHaritaSatiri + ").");
            if (tanimliGovdeler.size() != haritayaYerlesenRobotlar.size())
                throw new GecersizHaritaException(satirNo, "Tanimlanan tum robotlar haritaya yerlestirilmemis.");
        }

        robotlar.sort(Comparator.comparingInt(Robot::getId));
        return new Harita(genislik, yukseklik, izgaralar, robotlar);
    }
}
