import java.util.Scanner;

// Main.java - Module 3: Main application (Phase 1)
public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("========================================");
        System.out.println("   College Alumni Networking System");
        System.out.println("========================================");

        // Username
        String username;
        while (true) {
            System.out.print("Enter Username        : ");
            username = sc.nextLine();
            if (Validation.validateUsername(username)) break;
        }

        // Password
        String password;
        while (true) {
            System.out.print("Enter Password        : ");
            password = sc.nextLine();
            if (Validation.validatePassword(password)) break;
        }

        // Full name
        String name;
        while (true) {
            System.out.print("Enter Full Name       : ");
            name = sc.nextLine();
            if (Validation.validateName(name)) break;
        }

        // Email
        String email;
        while (true) {
            System.out.print("Enter Email           : ");
            email = sc.nextLine();
            if (Validation.validateEmail(email)) break;
        }

        // Graduation year
        int year;
        while (true) {
            System.out.print("Enter Graduation Year : ");
            String yearText = sc.nextLine();
            try {
                year = Integer.parseInt(yearText.trim());
            } catch (NumberFormatException e) {
                System.out.println("Graduation year must be a number.");
                continue;
            }
            if (Validation.validateGraduationYear(year)) break;
        }

        // Occupation
        System.out.print("Enter Occupation      : ");
        String occupation = sc.nextLine();

        Alumni alumni = new Alumni(username, password, name, email, year, occupation);

        System.out.println("\nRegistration Successful!");
        alumni.displayAlumni();

        sc.close();
    }
}