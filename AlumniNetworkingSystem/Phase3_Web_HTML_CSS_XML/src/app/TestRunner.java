package app;

import exception.InvalidAlumniException;
import service.Validation;

/** Phase 4: simple tests for valid and invalid inputs (no JUnit needed). */
public class TestRunner {
    interface Action { void run() throws Exception; }
    static int passed = 0, failed = 0;

    // expected = null means the input must be accepted; otherwise the message must contain this text
    static void expect(String name, String expected, Action a) {
        try {
            a.run();
            if (expected == null) { passed++; System.out.println("PASS  " + name); }
            else { failed++; System.out.println("FAIL  " + name + " (no exception)"); }
        } catch (InvalidAlumniException e) {
            if (expected != null && e.getMessage().contains(expected)) { passed++; System.out.println("PASS  " + name); }
            else { failed++; System.out.println("FAIL  " + name + " (" + e.getMessage() + ")"); }
        } catch (Exception e) { failed++; System.out.println("FAIL  " + name + " (" + e + ")"); }
    }

    public static void main(String[] args) {
        expect("valid input accepted", null, () -> Validation.validate("ananya", "Ananya Rao", "Strong@123", "a@b.com", "2018"));
        expect("empty username", "Username cannot be empty", () -> Validation.validate("  ", "A B", "Strong@123", "a@b.com", "2018"));
        expect("weak password (short)", "Password needs", () -> Validation.validate("u", "A B", "Ab1", "a@b.com", "2018"));
        expect("weak password (no digit)", "Password needs", () -> Validation.validate("u", "A B", "Abcdefgh", "a@b.com", "2018"));
        expect("invalid email", "valid email", () -> Validation.validate("u", "A B", "Strong@123", "not-an-email", "2018"));
        expect("year too old", "Graduation year", () -> Validation.validate("u", "A B", "Strong@123", "a@b.com", "1950"));
        expect("year not a number", "Graduation year", () -> Validation.validate("u", "A B", "Strong@123", "a@b.com", "abc"));
        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
