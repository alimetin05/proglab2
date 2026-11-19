package model;

public class RobotAnlikDurum {
    private final int id;
    private final String tipAdi;
    private final int x;
    private final int y;
    private final Yon yon;
    private final int enerji;
    private final RobotDurumu durum;

    public RobotAnlikDurum(Robot r) {
        this.id = r.getId();
        this.tipAdi = r.getGovde().getTipAdi();
        this.x = r.getX();
        this.y = r.getY();
        this.yon = r.getYon();
        this.enerji = r.getEnerji();
        this.durum = r.getDurum();
    }

    public int getId() { return id; }
    public String getTipAdi() { return tipAdi; }
    public int getX() { return x; }
    public int getY() { return y; }
    public Yon getYon() { return yon; }
    public int getEnerji() { return enerji; }
    public RobotDurumu getDurum() { return durum; }
}
