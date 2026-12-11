import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

// Alumni.java - Module 1: Alumni entity (Phase 1)
public class Alumni {

    private String username;
    private String password;
    private String name;
    private String email;
    private int graduationYear;
    private String occupation;

    // Default Constructor
    public Alumni() {
    }

    // Parameterized Constructor
    public Alumni(String username, String password, String name,
                  String email, int graduationYear, String occupation) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.email = email;
        this.graduationYear = graduationYear;
        this.occupation = occupation;
    }

    // Getter Methods
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public int getGraduationYear() { return graduationYear; }
    public String getOccupation() { return occupation; }

    // Setter Methods
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setGraduationYear(int graduationYear) { this.graduationYear = graduationYear; }
    public void setOccupation(String occupation) { this.occupation = occupation; }

    // Display Alumni Details
    public void displayAlumni() {
        System.out.println("\nAlumni Details");
        System.out.println("Username        : " + username);
        System.out.println("Password        : ********");
        System.out.println("Name            : " + name);
        System.out.println("Email           : " + email);
        System.out.println("Graduation Year : " + graduationYear);
        System.out.println("Occupation      : " + occupation);
    }

    // Save Alumni Details to data/alumni.csv (appends one line per alumni)
    public void saveToFile() {
        try {
            File folder = new File("data");
            if (!folder.exists()) {
                folder.mkdir();
            }

            FileWriter fw = new FileWriter("data/alumni.csv", true);
            fw.write(username + "," + password + "," + name + "," + email + ","
                    + graduationYear + "," + occupation + "\n");
            fw.close();

            System.out.println("Alumni details saved.");
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }
}