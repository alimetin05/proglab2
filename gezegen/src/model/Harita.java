package model;

import java.util.List;
import zemin.Zemin;

public class Harita {
    private final int genislik;
    private final int yukseklik;
    private final Zemin[][] izgaralar;
    private final List<Robot> robotlar;

    public Harita(int genislik, int yukseklik, Zemin[][] izgaralar, List<Robot> robotlar) {
        this.genislik = genislik;
        this.yukseklik = yukseklik;
        this.izgaralar = izgaralar;
        this.robotlar = robotlar;
    }

    public boolean sinirIcindeMi(int x, int y) {
        return x >= 0 && x < genislik && y >= 0 && y < yukseklik;
    }

    public boolean hucreDoluMu(int x, int y) {
        for (Robot r : robotlar) {
            if (r.haritadaAktifMi() && r.getX() == x && r.getY() == y) {
                return true;
            }
        }
        return false;
    }

    public Zemin zeminGetir(int x, int y) { return izgaralar[y][x]; }
    public int getGenislik() { return genislik; }
    public int getYukseklik() { return yukseklik; }
    public List<Robot> getRobotlar() { return robotlar; }
}
