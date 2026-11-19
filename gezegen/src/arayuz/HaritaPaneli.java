package arayuz;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import model.*;
import zemin.Zemin;

public class HaritaPaneli extends JPanel {
    private final Harita harita;
    private final List<SimulasyonKaresi> kareler;
    private int mevcutKareIndeks = 0;

    private static final Color[] ROBOT_RENKLERI = {
        new Color(224, 108, 83),  // R1 Mercan
        new Color(155, 107, 223), // R2 Mor
        new Color(56, 183, 120),  // R3 Yesil
        new Color(59, 164, 220),  // R4 Mavi
        new Color(235, 180, 52),  // R5 Sari
        new Color(225, 95, 155),  // R6 Pembe
        new Color(70, 200, 190),  // R7 Turkuaz
        new Color(180, 140, 100), // R8 Kahve
        new Color(170, 175, 190)  // R9 Gri
    };

    public HaritaPaneli(Harita harita, List<SimulasyonKaresi> kareler) {
        this.harita = harita;
        this.kareler = kareler;
        setBackground(new Color(24, 30, 42));
        setPreferredSize(new Dimension(640, 440));
    }

    public void setMevcutKareIndeks(int indeks) {
        this.mevcutKareIndeks = indeks;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int gen = harita.getGenislik();
        int yuk = harita.getYukseklik();
        int padSol = 32, padUst = 28, padSag = 16, padAlt = 16;

        int hucreBoyut = Math.min((getWidth() - padSol - padSag) / gen,
                                  (getHeight() - padUst - padAlt) / yuk);
        hucreBoyut = Math.max(hucreBoyut, 24);

        // Koordinat etiketleri
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.setColor(new Color(140, 152, 175));
        for (int x = 0; x < gen; x++) {
            g2.drawString(String.valueOf(x), padSol + x * hucreBoyut + hucreBoyut / 2 - 4, padUst - 8);
        }
        for (int y = 0; y < yuk; y++) {
            g2.drawString(String.valueOf(y), padSol - 20, padUst + y * hucreBoyut + hucreBoyut / 2 + 4);
        }

        // Zemin hucreleri
        for (int y = 0; y < yuk; y++) {
            for (int x = 0; x < gen; x++) {
                int px = padSol + x * hucreBoyut;
                int py = padUst + y * hucreBoyut;
                Zemin z = harita.zeminGetir(x, y);
                zeminCiz(g2, z.getSembol(), px, py, hucreBoyut);
            }
        }

        // Baslangic hucre halkalari
        if (!kareler.isEmpty()) {
            g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{4, 4}, 0));
            g2.setColor(new Color(160, 175, 200, 130));
            for (RobotAnlikDurum r : kareler.get(0).getRobotDurumlari()) {
                int cx = padSol + r.getX() * hucreBoyut + hucreBoyut / 2;
                int cy = padUst + r.getY() * hucreBoyut + hucreBoyut / 2;
                int cap = (int) (hucreBoyut * 0.62);
                g2.drawOval(cx - cap / 2, cy - cap / 2, cap, cap);
            }
        }

        // Robot hareket izleri (0..mevcutKareIndeks)
        if (!kareler.isEmpty()) {
            int robotSayisi = kareler.get(0).getRobotDurumlari().size();
            for (int rIdx = 0; rIdx < robotSayisi; rIdx++) {
                Color renk = ROBOT_RENKLERI[rIdx % ROBOT_RENKLERI.length];
                g2.setColor(new Color(renk.getRed(), renk.getGreen(), renk.getBlue(), 190));
                g2.setStroke(new BasicStroke(2.6f));

                List<Point> noktalar = new ArrayList<>();
                for (int k = 0; k <= mevcutKareIndeks; k++) {
                    RobotAnlikDurum durum = kareler.get(k).getRobotDurumlari().get(rIdx);
                    int ofset = (rIdx - robotSayisi / 2) * 3;
                    int cx = padSol + durum.getX() * hucreBoyut + hucreBoyut / 2;
                    int cy = padUst + durum.getY() * hucreBoyut + hucreBoyut / 2 + ofset;
                    if (noktalar.isEmpty() || !noktalar.get(noktalar.size() - 1).equals(new Point(cx, cy))) {
                        noktalar.add(new Point(cx, cy));
                    }
                }
                for (int i = 1; i < noktalar.size(); i++) {
                    Point p1 = noktalar.get(i - 1);
                    Point p2 = noktalar.get(i);
                    g2.drawLine(p1.x, p1.y, p2.x, p2.y);
                }
            }
        }

        // Mevcut karedeki robotlar
        if (!kareler.isEmpty()) {
            List<RobotAnlikDurum> durumlar = kareler.get(mevcutKareIndeks).getRobotDurumlari();
            for (int i = 0; i < durumlar.size(); i++) {
                RobotAnlikDurum r = durumlar.get(i);
                Color renk = ROBOT_RENKLERI[i % ROBOT_RENKLERI.length];
                int cx = padSol + r.getX() * hucreBoyut + hucreBoyut / 2;
                int cy = padUst + r.getY() * hucreBoyut + hucreBoyut / 2;
                int yaricap = (int) (hucreBoyut * 0.34);

                g2.setColor(renk);
                g2.fillOval(cx - yaricap, cy - yaricap, yaricap * 2, yaricap * 2);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawOval(cx - yaricap, cy - yaricap, yaricap * 2, yaricap * 2);

                // Yon oku
                int okX = cx + r.getYon().getDx() * (yaricap + 5);
                int okY = cy + r.getYon().getDy() * (yaricap + 5);
                g2.fillOval(okX - 3, okY - 3, 6, 6);

                // Robot ID
                g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                String etiket = String.valueOf(r.getId());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(etiket, cx - fm.stringWidth(etiket) / 2, cy + fm.getAscent() / 2 - 2);
            }
        }
    }

    private void zeminCiz(Graphics2D g2, char sembol, int x, int y, int boyut) {
        Color dolgu = switch (sembol) {
            case '.' -> new Color(41, 49, 68);
            case 'T' -> new Color(158, 118, 66);
            case 'K' -> new Color(82, 89, 105);
            case '~' -> new Color(24, 115, 122);
            case 'I' -> new Color(175, 218, 240);
            case 'X' -> new Color(26, 30, 40);
            case 'H' -> new Color(145, 102, 34);
            case 'L' -> new Color(195, 58, 38);
            default -> Color.DARK_GRAY;
        };

        g2.setColor(dolgu);
        g2.fillRect(x + 1, y + 1, boyut - 2, boyut - 2);

        g2.setColor(new Color(255, 255, 255, 45));
        g2.setFont(new Font("Monospaced", Font.BOLD, 11));
        if (sembol != '.') {
            g2.drawString(String.valueOf(sembol), x + 5, y + 14);
        }

        g2.setColor(new Color(55, 65, 88));
        g2.drawRect(x, y, boyut, boyut);
    }
}
