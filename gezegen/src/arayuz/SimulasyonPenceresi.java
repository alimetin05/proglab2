package arayuz;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import komut.Komut;
import model.*;

public class SimulasyonPenceresi extends JFrame {
    private final List<SimulasyonKaresi> kareler;
    private final List<Komut> komutlar;
    private int mevcutKare = 0;

    private final HaritaPaneli haritaPaneli;
    private final JLabel kareBilgiLabel = new JLabel();
    private final JLabel teslimSayiLabel = new JLabel();
    private final JLabel enerjiToplamLabel = new JLabel();
    private final JLabel aciklamaLabel = new JLabel();
    private final JPanel komutSeridiPaneli = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
    private final JPanel robotKartlariPaneli = new JPanel();
    private final Timer oynaticiTimer;
    private final JButton oynatBtn = new JButton("Oynat");

    public SimulasyonPenceresi(Harita harita, List<Komut> komutlar, List<SimulasyonKaresi> kareler) {
        this.komutlar = komutlar;
        this.kareler = kareler;

        setTitle("Gezegen Postacilari - Simulasyon");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(18, 23, 33));
        setLayout(new BorderLayout(12, 12));

        // Ust Baslik
        JPanel ustPanel = new JPanel(new BorderLayout());
        ustPanel.setBackground(new Color(18, 23, 33));
        ustPanel.setBorder(new EmptyBorder(12, 16, 0, 16));
        JLabel baslik = new JLabel("Gezegen Postacilari");
        baslik.setForeground(Color.WHITE);
        baslik.setFont(new Font("SansSerif", Font.BOLD, 22));
        JLabel altBaslik = new JLabel("Ayni komut listesi, farkli robot govdeleri. Amac: paketleri teslim rampasina ulastirmak.");
        altBaslik.setForeground(new Color(155, 168, 190));
        ustPanel.add(baslik, BorderLayout.NORTH);
        ustPanel.add(altBaslik, BorderLayout.SOUTH);
        add(ustPanel, BorderLayout.NORTH);

        // Sol Bolum: Harita + Kontroller
        JPanel solAnaPanel = new JPanel(new BorderLayout(8, 8));
        solAnaPanel.setBackground(new Color(18, 23, 33));
        solAnaPanel.setBorder(new EmptyBorder(0, 16, 16, 0));

        haritaPaneli = new HaritaPaneli(harita, kareler);
        solAnaPanel.add(haritaPaneli, BorderLayout.CENTER);

        // Kontrol Dugmeleri ve Ozet
        JPanel altKontrolPaneli = new JPanel(new BorderLayout(8, 8));
        altKontrolPaneli.setBackground(new Color(26, 33, 46));
        altKontrolPaneli.setBorder(new EmptyBorder(10, 12, 10, 12));

        JPanel butonBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        butonBar.setOpaque(false);

        JButton basaBtn = stilButon("Basa");
        JButton geriBtn = stilButon("Geri");
        oynatBtn.setBackground(new Color(230, 145, 35));
        oynatBtn.setForeground(Color.BLACK);
        oynatBtn.setFocusPainted(false);
        JButton ileriBtn = stilButon("Ileri");
        JButton sonrakiKomutBtn = stilButon("Sonraki komut");
        JButton sonaBtn = stilButon("Sona");

        JSlider hizSlider = new JSlider(100, 1000, 450);
        hizSlider.setOpaque(false);
        hizSlider.setPreferredSize(new Dimension(90, 24));
        JLabel hizLbl = new JLabel("Hiz");
        hizLbl.setForeground(new Color(170, 180, 200));

        butonBar.add(basaBtn);
        butonBar.add(geriBtn);
        butonBar.add(oynatBtn);
        butonBar.add(ileriBtn);
        butonBar.add(sonrakiKomutBtn);
        butonBar.add(sonaBtn);
        butonBar.add(hizLbl);
        butonBar.add(hizSlider);

        kareBilgiLabel.setForeground(new Color(170, 180, 200));
        butonBar.add(Box.createHorizontalStrut(10));
        butonBar.add(kareBilgiLabel);

        // Metrikler + Komut Listesi
        JPanel ozetPanel = new JPanel(new BorderLayout(12, 4));
        ozetPanel.setOpaque(false);

        JPanel sayacPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 2));
        sayacPanel.setOpaque(false);
        teslimSayiLabel.setForeground(Color.WHITE);
        teslimSayiLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        enerjiToplamLabel.setForeground(Color.WHITE);
        enerjiToplamLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        sayacPanel.add(teslimSayiLabel);
        sayacPanel.add(enerjiToplamLabel);

        komutSeridiPaneli.setOpaque(false);
        aciklamaLabel.setForeground(new Color(200, 210, 228));
        aciklamaLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

        ozetPanel.add(sayacPanel, BorderLayout.WEST);
        ozetPanel.add(komutSeridiPaneli, BorderLayout.CENTER);
        ozetPanel.add(aciklamaLabel, BorderLayout.SOUTH);

        altKontrolPaneli.add(butonBar, BorderLayout.NORTH);
        altKontrolPaneli.add(ozetPanel, BorderLayout.CENTER);
        solAnaPanel.add(altKontrolPaneli, BorderLayout.SOUTH);
        add(solAnaPanel, BorderLayout.CENTER);

        // Sag Bolum: Zemin Rehberi + Robotlar
        JPanel sagPanel = new JPanel();
        sagPanel.setLayout(new BoxLayout(sagPanel, BoxLayout.Y_AXIS));
        sagPanel.setBackground(new Color(26, 33, 46));
        sagPanel.setBorder(new EmptyBorder(12, 14, 12, 14));
        sagPanel.setPreferredSize(new Dimension(310, 560));

        JLabel rehberBaslik = new JLabel("Zemin Rehberi");
        rehberBaslik.setForeground(Color.WHITE);
        rehberBaslik.setFont(new Font("SansSerif", Font.BOLD, 15));
        sagPanel.add(rehberBaslik);
        sagPanel.add(Box.createVerticalStrut(6));

        String[][] rehberSatirlari = {
            {".  Duz zemin", "Her govde icin 1 enerji."},
            {"T  Toz firtinasi", "2 enerji. Havali 1 enerjiyle savrulur."},
            {"K  Kraterli kaya", "Paletli/Kizakli 3, Havali 1, Sicrayan 2 (atlar)."},
            {"~  Metan golu", "Yalnizca Havali ve Yuzen gecer (1 enerji)."},
            {"I  Buz kabugu", "Kizakli 1 enerjiyle kayar. Havali 1, diger 2."},
            {"X  Engel", "Hicbir robot gecemez."},
            {"H  Teslim rampasi", "Giren robot 1 enerjiyle teslim eder."},
            {"L  Lav zemini (Ozel)", "Yalnizca Havali robot gecer (2 enerji)."}
        };
        for (String[] satir : rehberSatirlari) {
            JLabel l1 = new JLabel("<html><b>" + satir[0] + ":</b> " + satir[1] + "</html>");
            l1.setForeground(new Color(185, 196, 215));
            l1.setFont(new Font("SansSerif", Font.PLAIN, 11));
            sagPanel.add(l1);
            sagPanel.add(Box.createVerticalStrut(4));
        }

        sagPanel.add(Box.createVerticalStrut(12));
        JLabel robotBaslik = new JLabel("Robotlar");
        robotBaslik.setForeground(Color.WHITE);
        robotBaslik.setFont(new Font("SansSerif", Font.BOLD, 15));
        sagPanel.add(robotBaslik);
        sagPanel.add(Box.createVerticalStrut(6));

        robotKartlariPaneli.setLayout(new BoxLayout(robotKartlariPaneli, BoxLayout.Y_AXIS));
        robotKartlariPaneli.setOpaque(false);
        sagPanel.add(robotKartlariPaneli);

        JPanel sagSarmalayici = new JPanel(new BorderLayout());
        sagSarmalayici.setBackground(new Color(18, 23, 33));
        sagSarmalayici.setBorder(new EmptyBorder(0, 0, 16, 16));
        sagSarmalayici.add(sagPanel, BorderLayout.CENTER);
        add(sagSarmalayici, BorderLayout.EAST);

        // Timer ve Buton Olaylari
        oynaticiTimer = new Timer(450, e -> {
            if (mevcutKare < kareler.size() - 1) {
                kareGuncelle(mevcutKare + 1);
            } else {
                ((Timer) e.getSource()).stop();
                oynatBtn.setText("Oynat");
            }
        });

        hizSlider.addChangeListener(e -> oynaticiTimer.setDelay(1100 - hizSlider.getValue()));

        basaBtn.addActionListener(e -> { durdur(); kareGuncelle(0); });
        geriBtn.addActionListener(e -> { durdur(); if (mevcutKare > 0) kareGuncelle(mevcutKare - 1); });
        ileriBtn.addActionListener(e -> { durdur(); if (mevcutKare < kareler.size() - 1) kareGuncelle(mevcutKare + 1); });
        sonaBtn.addActionListener(e -> { durdur(); kareGuncelle(kareler.size() - 1); });
        sonrakiKomutBtn.addActionListener(e -> {
            durdur();
            int suAnkiKomut = kareler.get(mevcutKare).getKomutNo();
            for (int i = mevcutKare + 1; i < kareler.size(); i++) {
                if (kareler.get(i).getKomutNo() != suAnkiKomut) {
                    kareGuncelle(i);
                    return;
                }
            }
            kareGuncelle(kareler.size() - 1);
        });
        oynatBtn.addActionListener(e -> {
            if (oynaticiTimer.isRunning()) {
                durdur();
            } else {
                if (mevcutKare >= kareler.size() - 1) kareGuncelle(0);
                oynaticiTimer.start();
                oynatBtn.setText("Duraklat");
            }
        });

        kareGuncelle(0);
        pack();
        setLocationRelativeTo(null);
    }

    private void durdur() {
        oynaticiTimer.stop();
        oynatBtn.setText("Oynat");
    }

    private JButton stilButon(String yazi) {
        JButton btn = new JButton(yazi);
        btn.setBackground(new Color(45, 55, 75));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }

    private void kareGuncelle(int yeniKare) {
        this.mevcutKare = yeniKare;
        haritaPaneli.setMevcutKareIndeks(mevcutKare);

        SimulasyonKaresi kare = kareler.get(mevcutKare);
        kareBilgiLabel.setText(String.format("Kare %d / %d (komut %d / %d)",
                mevcutKare, kareler.size() - 1, kare.getKomutNo(), kare.getToplamKomut()));
        aciklamaLabel.setText(kare.getAciklama());

        int teslim = 0, toplamEnerji = 0;
        robotKartlariPaneli.removeAll();
        for (RobotAnlikDurum r : kare.getRobotDurumlari()) {
            if (r.getDurum() == RobotDurumu.TESLIM) teslim++;
            toplamEnerji += r.getEnerji();

            JPanel kart = new JPanel(new BorderLayout());
            kart.setBackground(new Color(35, 44, 62));
            kart.setBorder(new EmptyBorder(6, 8, 6, 8));
            kart.setMaximumSize(new Dimension(290, 44));

            String durumYazi = switch (r.getDurum()) {
                case TESLIM -> "paketi teslim etti";
                case ENERJISIZ -> "enerjisiz";
                case AKTIF -> "yolda";
            };
            JLabel sol = new JLabel(String.format("R%d %s (%d,%d)", r.getId(), r.getTipAdi(), r.getX(), r.getY()));
            sol.setForeground(Color.WHITE);
            sol.setFont(new Font("SansSerif", Font.BOLD, 12));

            JLabel sag = new JLabel(String.format("enerji %d | %s", r.getEnerji(), durumYazi));
            sag.setForeground(r.getDurum() == RobotDurumu.TESLIM ? new Color(90, 215, 145) : new Color(180, 195, 215));
            sag.setFont(new Font("SansSerif", Font.PLAIN, 11));

            kart.add(sol, BorderLayout.WEST);
            kart.add(sag, BorderLayout.EAST);
            robotKartlariPaneli.add(kart);
            robotKartlariPaneli.add(Box.createVerticalStrut(5));
        }

        teslimSayiLabel.setText(String.format("%d / %d teslim", teslim, kare.getRobotDurumlari().size()));
        enerjiToplamLabel.setText(String.format("%d kalan enerji", toplamEnerji));

        komutSeridiPaneli.removeAll();
        for (int i = 0; i < komutlar.size(); i++) {
            JLabel chip = new JLabel(" " + (i + 1) + " " + komutlar.get(i).getMetin() + " ");
            chip.setOpaque(true);
            boolean aktif = (i + 1 == kare.getKomutNo());
            chip.setBackground(aktif ? new Color(230, 145, 35) : new Color(40, 49, 68));
            chip.setForeground(aktif ? Color.BLACK : new Color(190, 200, 220));
            chip.setFont(new Font("SansSerif", Font.BOLD, 11));
            komutSeridiPaneli.add(chip);
        }

        robotKartlariPaneli.revalidate();
        robotKartlariPaneli.repaint();
        komutSeridiPaneli.revalidate();
        komutSeridiPaneli.repaint();
    }
}
