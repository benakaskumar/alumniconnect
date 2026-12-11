package exception;

/**
 * Custom checked exception for invalid alumni data, registration failures,
 * or authentication errors.
 */
public class InvalidAlumniException extends Exception {
    public InvalidAlumniException(String message) {
        super(message);
    }

    public InvalidAlumniException(String message, Throwable cause) {
        super(message, cause);
    }
}

