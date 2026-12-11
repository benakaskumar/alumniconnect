package app;
import java.util.List;
import java.util.Scanner;
import model.Alumni;
import service.AlumniOperations;
import service.AlumniService;

public class Main {

    private static String readLine(Scanner sc, String prompt) {
        System.out.print(prompt);
        if (!sc.hasNextLine()) {
            return null;
        }
        return sc.nextLine();
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        AlumniOperations service = new AlumniService();

        System.out.println("========================================");
        System.out.println("   College Alumni Networking System");
        System.out.println("========================================");

        boolean running = true;
        while (running) {
            System.out.println("\n1. Register   2. Login   3. List alumni");
            System.out.println("4. Search     5. Check batchmates   0. Exit");
            String choice = readLine(sc, "Choose : ");
            if (choice == null) {
                break;
            }
            choice = choice.trim();

            if (choice.equals("1")) {
                register(sc, service);
            } else if (choice.equals("2")) {
                String u = readLine(sc, "Enter Username : ");
                String p = readLine(sc, "Enter Password : ");
                if (u == null || p == null) {
                    break;
                }
                if (service.login(u, p)) {
                    System.out.println("\nLogin Successful! Welcome, "
                            + service.findByUsername(u.trim()).getName());
                } else {
                    System.out.println("\nLogin Failed.");
                }
            } else if (choice.equals("3")) {
                for (Alumni a : service.getAll()) {
                    a.displayAlumni();
                }
            } else if (choice.equals("4")) {
                String keyword = readLine(sc, "Enter keyword : ");
                if (keyword == null) {
                    break;
                }
                List<Alumni> found = service.search(keyword);
                for (Alumni a : found) {
                    a.displayAlumni();
                }
                System.out.println("\n" + found.size() + " alumni found.");
            } else if (choice.equals("5")) {
                String firstUsername = readLine(sc, "First username  : ");
                String secondUsername = readLine(sc, "Second username : ");
                if (firstUsername == null || secondUsername == null) {
                    break;
                }
                Alumni a1 = service.findByUsername(firstUsername.trim());
                Alumni a2 = service.findByUsername(secondUsername.trim());
                if (a1 == null || a2 == null) {
                    System.out.println("Alumni not found.");
                } else if (service.canConnect(a1, a2)) {
                    System.out.println("Batchmates - they can connect.");
                } else {
                    System.out.println("Not in the same batch and department.");
                }
            } else if (choice.equals("0")) {
                running = false;
            } else {
                System.out.println("Invalid choice.");
            }
        }
        sc.close();
    }

    private static void register(Scanner sc, AlumniOperations service) {
        String username = readLine(sc, "Enter Username        : ");
        String password = readLine(sc, "Enter Password        : ");
        String name = readLine(sc, "Enter Full Name       : ");
        String email = readLine(sc, "Enter Email           : ");
        String yearText = readLine(sc, "Enter Graduation Year : ");
        String department = readLine(sc, "Enter Department      : ");
        String occupation = readLine(sc, "Enter Occupation      : ");

        if (username == null || password == null || name == null || email == null ||
                yearText == null || department == null || occupation == null) {
            return;
        }

        int year;
        try {
            year = Integer.parseInt(yearText.trim());
        } catch (NumberFormatException e) {
            System.out.println("Validation Error: Graduation year must be a number.");
            System.out.println("\nRegistration Failed.");
            return;
        }

        Alumni alumni = new Alumni(username, password, name, email, year, department, occupation);

        if (service.register(alumni)) {
            System.out.println("\nRegistration Successful!");
            alumni.displayAlumni();
        } else {
            System.out.println("\nRegistration Failed.");
        }
    }
}
