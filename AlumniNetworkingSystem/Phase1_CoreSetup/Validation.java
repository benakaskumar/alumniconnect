import java.util.Calendar;

// Validation.java - Module 2: Validation logic using Java string handling (Phase 1)
public class Validation {

    // Username Validation
    public static boolean validateUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            System.out.println("Username cannot be empty.");
            return false;
        }
        if (username.trim().length() < 5) {
            System.out.println("Username should contain at least 5 characters.");
            return false;
        }
        return true;
    }

    // Password Validation
    public static boolean validatePassword(String password) {
        if (password == null || password.length() < 8) {
            System.out.println("Password should contain at least 8 characters.");
            return false;
        }
        boolean upper = false, digit = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isUpperCase(c)) upper = true;
            if (Character.isDigit(c)) digit = true;
        }
        if (!upper) {
            System.out.println("Password should contain at least one uppercase letter.");
            return false;
        }
        if (!digit) {
            System.out.println("Password should contain at least one digit.");
            return false;
        }
        return true;
    }

    // Name Validation
    public static boolean validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            System.out.println("Name cannot be empty.");
            return false;
        }
        return true;
    }

    // Email Validation
    public static boolean validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            System.out.println("Email cannot be empty.");
            return false;
        }
        int at = email.indexOf('@');
        int dot = email.lastIndexOf('.');
        if (at < 1 || dot < at + 2 || dot >= email.length() - 1 || email.contains(" ")) {
            System.out.println("Enter a valid email such as name@example.com.");
            return false;
        }
        return true;
    }

    // Graduation Year Validation
    public static boolean validateGraduationYear(int year) {
        int current = Calendar.getInstance().get(Calendar.YEAR);
        if (year < 1980 || year > current) {
            System.out.println("Graduation year must be between 1980 and " + current + ".");
            return false;
        }
        return true;
    }
}
