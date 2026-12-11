package model;

/** Core entity of the system (Phase 1): one alumnus or administrator. */
public class Alumni {
    private final String username;
    private String passwordHash, name, email, department, occupation, company;
    private int graduationYear;
    private boolean verified, admin;

    public Alumni(String username, String passwordHash, String name, String email, int graduationYear,
                  String department, String occupation, String company, boolean verified, boolean admin) {
        this.username = username; this.passwordHash = passwordHash; this.name = name; this.email = email;
        this.graduationYear = graduationYear; this.department = department; this.occupation = occupation;
        this.company = company; this.verified = verified; this.admin = admin;
    }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public int getGraduationYear() { return graduationYear; }
    public String getDepartment() { return department; }
    public String getOccupation() { return occupation; }
    public String getCompany() { return company; }
    public boolean isVerified() { return verified; }
    public boolean isAdmin() { return admin; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setOccupation(String occupation) { this.occupation = occupation; }
    public void setCompany(String company) { this.company = company; }
    public void setVerified(boolean verified) { this.verified = verified; }

    /** Display method required by Phase 1. */
    public void display() {
        System.out.printf("%-12s %-18s %-5d %-5s %s @ %s%n", username, name, graduationYear, department, occupation, company);
    }
}
