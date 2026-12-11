package model;

/**
 * Phase 4: Core Alumni entity.
 * Represents an alumnus or administrator with academic, professional, and authentication details.
 */
public class Alumni {
    private final String username;
    private String passwordHash;
    private String name;
    private String email;
    private int graduationYear;
    private String department;
    private String occupation;
    private String company;
    private boolean verified;
    private boolean admin;

    // Default constructor
    public Alumni() {
        this("", "", "", "", 2020, "", "", "", false, false);
    }

    // Parameterized constructor
    public Alumni(String username, String passwordHash, String name, String email, int graduationYear,
                  String department, String occupation, String company, boolean verified, boolean admin) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.name = name;
        this.email = email;
        this.graduationYear = graduationYear;
        this.department = department;
        this.occupation = occupation;
        this.company = company;
        this.verified = verified;
        this.admin = admin;
    }

    // Getters and Setters
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public int getGraduationYear() { return graduationYear; }
    public void setGraduationYear(int graduationYear) { this.graduationYear = graduationYear; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getOccupation() { return occupation; }
    public void setOccupation(String occupation) { this.occupation = occupation; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }

    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }

    public boolean isAdmin() { return admin; }
    public void setAdmin(boolean admin) { this.admin = admin; }

    /** Formatted display method */
    public void display() {
        System.out.printf("%-12s %-18s %-5d %-6s %-20s %-20s %-8s%n",
                username, name, graduationYear, department, occupation, company,
                (verified ? "Verified" : "Pending"));
    }
}

