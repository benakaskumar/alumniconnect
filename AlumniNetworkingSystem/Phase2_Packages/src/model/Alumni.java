package model;

public class Alumni {

    private String username;
    private String password;
    private String name;
    private String email;
    private int graduationYear;
    private String department;
    private String occupation;

    // Constructor
    public Alumni(String username, String password, String name, String email,
                  int graduationYear, String department, String occupation) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.email = email;
        this.graduationYear = graduationYear;
        this.department = department;
        this.occupation = occupation;
    }

    // Getters
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public int getGraduationYear() { return graduationYear; }
    public String getDepartment() { return department; }
    public String getOccupation() { return occupation; }

    // Display Method
    public void displayAlumni() {
        System.out.println("\nAlumni Details");
        System.out.println("Username        : " + username);
        System.out.println("Name            : " + name);
        System.out.println("Email           : " + email);
        System.out.println("Graduation Year : " + graduationYear);
        System.out.println("Department      : " + department);
        System.out.println("Occupation      : " + occupation);
    }
}
