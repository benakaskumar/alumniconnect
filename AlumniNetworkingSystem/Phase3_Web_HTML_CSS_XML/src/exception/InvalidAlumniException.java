package exception;

/** Single custom exception; the message says which input was invalid (same style as Phase 2). */
public class InvalidAlumniException extends Exception {
    public InvalidAlumniException(String message) {
        super(message);
    }
}
