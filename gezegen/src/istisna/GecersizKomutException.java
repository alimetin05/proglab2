package istisna;

public class GecersizKomutException extends Exception {
    private final int satirNo;

    public GecersizKomutException(int satirNo, String neden) {
        super("Komut Hatasi [Satir " + satirNo + "]: " + neden);
        this.satirNo = satirNo;
    }

    public int getSatirNo() { return satirNo; }
}
