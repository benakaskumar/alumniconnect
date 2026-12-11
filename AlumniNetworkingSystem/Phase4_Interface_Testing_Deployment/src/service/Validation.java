package service;

import exception.InvalidAlumniException;
import java.util.Calendar;

/**
 * Input validation logic using core string handling and regular expressions.
 * Throws InvalidAlumniException with specific, actionable messages.
 */
public class Validation {

    public static int parseYear(String s) throws InvalidAlumniException {
        if (s == null || s.trim().isEmpty()) {
            throw new InvalidAlumniException("Graduation year cannot be empty.");
        }
        try {
            int y = Integer.parseInt(s.trim());
            int currentYear = Calendar.getInstance().get(Calendar.YEAR);
            if (y < 1980 || y > currentYear) {
                throw new InvalidAlumniException("Graduation year must be between 1980 and " + currentYear + ".");
            }
            return y;
        } catch (NumberFormatException e) {
            throw new InvalidAlumniException("Graduation year must be a valid 4-digit number.");
        }
    }

    public static void validate(String username, String name, String password, String email, String year)
            throws InvalidAlumniException {
        if (username == null || username.trim().isEmpty()) {
            throw new InvalidAlumniException("Username cannot be empty.");
        }
        if (username.trim().length() < 3) {
            throw new InvalidAlumniException("Username must be at least 3 characters long.");
        }
        if (!username.trim().matches("^[a-zA-Z0-9_]+$")) {
            throw new InvalidAlumniException("Username can only contain letters, numbers, and underscores.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidAlumniException("Full name is required.");
        }
        if (password == null || password.length() < 8 || !password.matches(".*[A-Z].*") || !password.matches(".*\\d.*")) {
            throw new InvalidAlumniException("Password needs 8+ characters, one uppercase letter and one digit.");
        }
        if (email == null || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$")) {
            throw new InvalidAlumniException("Enter a valid email such as name@example.com.");
        }
        parseYear(year);
    }
}

