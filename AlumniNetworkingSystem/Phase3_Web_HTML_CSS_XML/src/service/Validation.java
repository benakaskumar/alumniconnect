package service;

import exception.*;
import java.util.Calendar;

/** Input validation using string handling; throws the custom exceptions. */
public class Validation {
    public static int parseYear(String s) throws InvalidAlumniException {
        try {
            int y = Integer.parseInt(s == null ? "" : s.trim());
            if (y < 1980 || y > Calendar.getInstance().get(Calendar.YEAR)) throw new InvalidAlumniException("Graduation year must be between 1980 and the current year.");
            return y;
        } catch (NumberFormatException e) { throw new InvalidAlumniException("Graduation year must be between 1980 and the current year."); }
    }
    public static void validate(String username, String name, String password, String email, String year) throws InvalidAlumniException {
        if (username == null || username.trim().isEmpty()) throw new InvalidAlumniException("Username cannot be empty.");
        if (name == null || name.trim().isEmpty()) throw new InvalidAlumniException("Full name is required.");
        if (password == null || password.length() < 8 || !password.matches(".*[A-Z].*") || !password.matches(".*\\d.*"))
            throw new InvalidAlumniException("Password needs 8+ characters, one uppercase letter and one digit.");
        if (email == null || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$")) throw new InvalidAlumniException("Enter a valid email such as name@example.com.");
        parseYear(year);
    }
}
