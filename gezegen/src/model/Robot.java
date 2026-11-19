package model;

import govde.Govde;

public class Robot {
    private final int id;
    private final Govde govde;
    private int x;
    private int y;
    private Yon yon;
    private int enerji;
    private RobotDurumu durum;

    public Robot(int id, Govde govde, int baslangicX, int baslangicY, int baslangicEnerji) {
        this.id = id;
        this.govde = govde;
        this.x = baslangicX;
        this.y = baslangicY;
        this.yon = Yon.E;
        this.enerji = baslangicEnerji;
        this.durum = RobotDurumu.AKTIF;
    }

    public boolean hareketEdebilirMi() { return this.durum == RobotDurumu.AKTIF; }
    public boolean haritadaAktifMi() { return this.durum == RobotDurumu.AKTIF || this.durum == RobotDurumu.ENERJISIZ; }
    public boolean enerjiYeterliMi(int maliyet) { return this.enerji >= maliyet; }
    public void enerjiHarca(int miktar) { this.enerji -= miktar; }
    public void konumGuncelle(int yeniX, int yeniY) { this.x = yeniX; this.y = yeniY; }

    public void sagaDon() { if (hareketEdebilirMi()) this.yon = this.yon.sagaDon(); }
    public void solaDon() { if (hareketEdebilirMi()) this.yon = this.yon.solaDon(); }
    public void enerjisizYap() { this.durum = RobotDurumu.ENERJISIZ; }
    public void paketiTeslimEt() { this.durum = RobotDurumu.TESLIM; }

    public int getId() { return id; }
    public Govde getGovde() { return govde; }
    public int getX() { return x; }
    public int getY() { return y; }
    public Yon getYon() { return yon; }
    public int getEnerji() { return enerji; }
    public RobotDurumu getDurum() { return durum; }

    @Override
    public String toString() {
        return String.format("ROBOT %d %s KONUM %d %d YON %s ENERJI %d DURUM %s",
                id, govde.getTipAdi(), x, y, yon.name(), enerji, durum.name());
    }
}
