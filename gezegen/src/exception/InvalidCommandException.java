package exception;

public class InvalidCommandException extends Exception {
    public InvalidCommandException(int line_no, String message) {
        super("Komut Hatasi [Satir " + line_no + "]: " + message);
    }
}
