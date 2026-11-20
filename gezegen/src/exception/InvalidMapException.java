package exception;

public class InvalidMapException extends Exception {
    public InvalidMapException(int line_no, String message) {
        super("Harita Hatasi [Satir " + line_no + "]: " + message);
    }
}
