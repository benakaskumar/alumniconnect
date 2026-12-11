package service;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import exception.InvalidAlumniException;
import model.Alumni;

public class AlumniService implements AlumniOperations {

    // In-memory store (collections) used before a database/XML layer is added
    private final List<Alumni> alumniList = new ArrayList<Alumni>();

    public AlumniService() {
        alumniList.add(new Alumni("ananya", "Demo@1234", "Ananya Rao", "ananya@mail.com", 2018, "MCA", "Software Engineer"));
        alumniList.add(new Alumni("rahul01", "Demo@1234", "Rahul Menon", "rahul@mail.com", 2018, "MCA", "Engineering Manager"));
        alumniList.add(new Alumni("meera", "Demo@1234", "Meera Nair", "meera@mail.com", 2019, "BCA", "Data Scientist"));
    }

    // Throws the custom exception for every kind of invalid input
    private void check(Alumni a) throws InvalidAlumniException {
        if (a.getUsername() == null || a.getUsername().trim().isEmpty()) {
            throw new InvalidAlumniException("Username cannot be empty.");
        }
        if (a.getUsername().trim().length() < 5) {
            throw new InvalidAlumniException("Username should contain at least 5 characters.");
        }
        String p = a.getPassword();
        if (p == null || p.length() < 8 || !p.matches(".*[A-Z].*") || !p.matches(".*\\d.*")) {
            throw new InvalidAlumniException(
                    "Weak password. Use 8+ characters with an uppercase letter and a digit.");
        }
        if (a.getName() == null || a.getName().trim().isEmpty()) {
            throw new InvalidAlumniException("Name cannot be empty.");
        }
        String e = a.getEmail();
        if (e == null || !e.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$")) {
            throw new InvalidAlumniException("Invalid email address.");
        }
        int current = Calendar.getInstance().get(Calendar.YEAR);
        if (a.getGraduationYear() < 1980 || a.getGraduationYear() > current) {
            throw new InvalidAlumniException(
                    "Graduation year must be between 1980 and " + current + ".");
        }
        if (a.getDepartment() == null || a.getDepartment().trim().isEmpty()) {
            throw new InvalidAlumniException("Department cannot be empty.");
        }
    }

    @Override
    public boolean validateAlumni(Alumni alumni) {
        try {
            check(alumni);
            return true;
        } catch (InvalidAlumniException e) {
            System.out.println("Validation Error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean register(Alumni alumni) {
        if (!validateAlumni(alumni)) {
            return false;
        }
        try {
            if (findByUsername(alumni.getUsername()) != null) {
                throw new InvalidAlumniException("Username already exists.");
            }
            alumniList.add(alumni);
            return true;
        } catch (InvalidAlumniException e) {
            System.out.println("Validation Error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean login(String username, String password) {
        try {
            Alumni a = findByUsername(username == null ? "" : username.trim());
            if (a == null || !a.getPassword().equals(password)) {
                throw new InvalidAlumniException("Username or password is incorrect.");
            }
            return true;
        } catch (InvalidAlumniException e) {
            System.out.println("Login Error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean canConnect(Alumni a1, Alumni a2) {
        return a1.getDepartment().equalsIgnoreCase(a2.getDepartment())
                && a1.getGraduationYear() == a2.getGraduationYear();
    }

    @Override
    public Alumni findByUsername(String username) {
        for (Alumni a : alumniList) {
            if (a.getUsername().equalsIgnoreCase(username)) {
                return a;
            }
        }
        return null;
    }

    @Override
    public List<Alumni> search(String keyword) {
        List<Alumni> result = new ArrayList<Alumni>();
        String k = keyword.trim().toLowerCase();
        for (Alumni a : alumniList) {
            String text = (a.getName() + a.getDepartment() + a.getOccupation()).toLowerCase();
            if (text.contains(k)) {
                result.add(a);
            }
        }
        return result;
    }

    @Override
    public List<Alumni> getAll() {
        return alumniList;
    }
}
