package istisna;

public class GecersizHaritaException extends Exception {
    private final int satirNo;

    public GecersizHaritaException(int satirNo, String neden) {
        super("Harita Hatasi [Satir " + satirNo + "]: " + neden);
        this.satirNo = satirNo;
    }

    public int getSatirNo() { return satirNo; }
}
