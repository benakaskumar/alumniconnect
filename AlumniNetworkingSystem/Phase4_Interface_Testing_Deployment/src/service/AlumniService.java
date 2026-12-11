package service;

import exception.InvalidAlumniException;
import model.Alumni;
import model.Announcement;
import model.Event;
import model.NetworkData;
import storage.AlumniStore;

import java.util.ArrayList;
import java.util.List;

/**
 * Service implementation containing core business logic.
 * Enforces validation, handles search, batchmate matching, and auto-persists to storage.
 */
public class AlumniService implements AlumniOperations {
    private final AlumniStore store;
    private NetworkData data;

    public AlumniService(AlumniStore store) {
        this.store = store;
        try {
            if (store != null && store.exists()) {
                data = store.load();
                if (data.getAlumni().isEmpty()) {
                    data = seed();
                    store.save(data);
                }
            } else {
                data = seed();
                if (store != null) {
                    store.save(data);
                }
            }
        } catch (Exception e) {
            System.err.println("Notice: Initializing with memory seed data due to: " + e.getMessage());
            data = seed();
        }
    }

    private synchronized void save() {
        if (store != null) {
            try {
                store.save(data);
            } catch (Exception e) {
                System.err.println("Warning: Failed to persist changes: " + e.getMessage());
            }
        }
    }

    public static NetworkData seed() {
        NetworkData d = new NetworkData();
        String demoPass = PasswordUtil.hash("Demo@1234");
        String adminPass = PasswordUtil.hash("Admin@123");

        // Administrator account
        d.getAlumni().add(new Alumni("admin", adminPass, "Placement Cell Officer", "admin@college.edu",
                2000, "Placement", "Head of Alumni Relations", "College Administration", true, true));

        // Sample verified alumni
        String[][] sampleAlumni = {
                {"ananya", "Ananya Rao", "2018", "MCA", "Senior Software Engineer", "Infosys, Bengaluru", "1"},
                {"rahul", "Rahul Menon", "2016", "MCA", "Engineering Manager", "Flipkart, Bengaluru", "1"},
                {"divya", "Divya Shetty", "2020", "MBA", "Senior Product Analyst", "Swiggy, Bengaluru", "1"},
                {"karthik", "Karthik Gowda", "2015", "MCA", "Founder & CTO", "Agrotech AI, Kolar", "1"},
                {"meera", "Meera Nair", "2019", "BCA", "Staff Data Scientist", "Wipro, Chennai", "1"},
                {"sanjay", "Sanjay Kumar", "2021", "MCA", "Lead QA Automation Engineer", "TCS, Mysuru", "1"},
                {"priya_s", "Priya Sundaram", "2018", "MCA", "Solutions Architect", "AWS, Bengaluru", "1"},
                {"arjun_v", "Arjun Varma", "2017", "MBA", "Investment Vice President", "Goldman Sachs, Mumbai", "1"},
                {"sneha_k", "Sneha Kulkarni", "2022", "MCA", "Full Stack Developer", "Zerodha, Bengaluru", "1"},
                {"rohit_sharma", "Rohit Sharma", "2019", "BCA", "Lead UX Designer", "Adobe, Noida", "1"},
                {"tanvi_m", "Tanvi Mukhopadhyay", "2020", "MCA", "Cybersecurity Specialist", "Cisco, Bengaluru", "1"},
                {"vikas_j", "Vikas Joshi", "2015", "MCA", "Director of Engineering", "PhonePe, Bengaluru", "1"},
                {"fatima", "Fatima Sheikh", "2023", "MCA", "Cloud Engineer", "Microsoft, Hyderabad", "0"},
                {"birla", "Aditya Birla", "2024", "MCA", "Technology Consultant", "PwC, Bengaluru", "0"},
                {"deepak_p", "Deepak Patel", "2023", "BCA", "AI Research Associate", "IISc Hub, Bengaluru", "0"}
        };

        for (String[] a : sampleAlumni) {
            d.getAlumni().add(new Alumni(
                    a[0],
                    demoPass,
                    a[1],
                    a[0] + "@mail.com",
                    Integer.parseInt(a[2]),
                    a[3],
                    a[4],
                    a[5],
                    a[6].equals("1"),
                    false
            ));
        }

        // Campus events
        d.getEvents().add(new Event("Annual Alumni Homecoming & Gala Dinner 2026", "2026-12-20", "Main Campus Amphitheatre"));
        d.getEvents().add(new Event("Tech Panel: Generative AI & LLMs in Production", "2026-11-15", "Virtual (Google Meet)"));
        d.getEvents().add(new Event("Startup Pitch Sprint & Venture Mentorship", "2026-11-28", "Campus Innovation Hub"));
        d.getEvents().add(new Event("Global Alumni Mentorship Day & Mock Interviews", "2026-12-05", "Online & Seminar Hall 2"));
        d.getEvents().add(new Event("Women in Tech Leadership Roundtable", "2026-12-12", "Online Webinar"));
        d.getEvents().add(new Event("10-Year Milestone Reunion: Batch of 2016", "2026-12-27", "College Heritage Banquet Hall"));

        // Announcements
        d.getAnnouncements().add(new Announcement("Annual Alumni Meet 2026 Registrations Open", "2026-10-15",
                "Join us back on campus for grand batch reunions, department tours, and celebratory dinner."));
        d.getAnnouncements().add(new Announcement("Final Year Student Mentorship Drive 2026", "2026-10-22",
                "Alumni with 2+ years of industry experience are invited to mentor final year students."));
        d.getAnnouncements().add(new Announcement("Campus Placement Alumni Referral Channel Launched", "2026-10-28",
                "Alumni can now post direct hiring referrals and opening links through the placement cell."));
        d.getAnnouncements().add(new Announcement("Digital Library & IEEE Research Access for Alumni", "2026-11-01",
                "All verified alumni now receive complimentary off-campus digital library access."));

        return d;
    }

    @Override
    public synchronized void register(String username, String name, String password, String email, String year,
                                      String department, String occupation, String company) throws InvalidAlumniException {
        Validation.validate(username, name, password, email, year);
        if (find(username.trim()) != null) {
            throw new InvalidAlumniException("The username '" + username.trim() + "' is already taken. Please choose another.");
        }
        int parsedYear = Validation.parseYear(year);
        Alumni alumni = new Alumni(
                username.trim(),
                PasswordUtil.hash(password),
                name.trim(),
                email.trim(),
                parsedYear,
                department != null ? department.trim() : "",
                occupation != null ? occupation.trim() : "",
                company != null ? company.trim() : "",
                false, // pending verification by administrator
                false  // not admin
        );
        data.getAlumni().add(alumni);
        save();
    }

    @Override
    public synchronized Alumni login(String username, String password) throws InvalidAlumniException {
        if (username == null || username.trim().isEmpty()) {
            throw new InvalidAlumniException("Username cannot be empty.");
        }
        Alumni a = find(username.trim());
        if (a == null || password == null || !a.getPasswordHash().equals(PasswordUtil.hash(password))) {
            throw new InvalidAlumniException("Username or password is incorrect.");
        }
        if (!a.isVerified() && !a.isAdmin()) {
            throw new InvalidAlumniException("Your registration is currently pending administrator verification.");
        }
        return a;
    }

    @Override
    public synchronized Alumni find(String username) {
        if (username == null) return null;
        for (Alumni a : data.getAlumni()) {
            if (a.getUsername().equalsIgnoreCase(username.trim())) {
                return a;
            }
        }
        return null;
    }

    @Override
    public synchronized List<Alumni> search(String keyword, String year) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        List<Alumni> result = new ArrayList<Alumni>();
        for (Alumni a : data.getAlumni()) {
            if (a.isAdmin() || !a.isVerified()) continue;
            if (year != null && !year.trim().isEmpty() && !year.equals("All")) {
                if (!String.valueOf(a.getGraduationYear()).equals(year.trim())) continue;
            }
            String searchHaystack = (a.getName() + " " + a.getCompany() + " " + a.getOccupation() + " " + a.getDepartment()).toLowerCase();
            if (k.isEmpty() || searchHaystack.contains(k)) {
                result.add(a);
            }
        }
        return result;
    }

    @Override
    public synchronized List<Alumni> getBatchmates(int graduationYear) {
        List<Alumni> result = new ArrayList<Alumni>();
        for (Alumni a : data.getAlumni()) {
            if (a.isAdmin() || !a.isVerified()) continue;
            if (a.getGraduationYear() == graduationYear) {
                result.add(a);
            }
        }
        return result;
    }

    @Override
    public synchronized List<Alumni> pending() {
        List<Alumni> result = new ArrayList<Alumni>();
        for (Alumni a : data.getAlumni()) {
            if (!a.isAdmin() && !a.isVerified()) {
                result.add(a);
            }
        }
        return result;
    }

    @Override
    public synchronized List<Alumni> everyone() {
        return new ArrayList<Alumni>(data.getAlumni());
    }

    @Override
    public synchronized void verify(String username) {
        Alumni a = find(username);
        if (a != null) {
            a.setVerified(true);
            save();
        }
    }

    @Override
    public synchronized void delete(String username) {
        Alumni target = null;
        for (Alumni a : data.getAlumni()) {
            if (a.getUsername().equalsIgnoreCase(username)) {
                target = a;
                break;
            }
        }
        if (target != null && !target.isAdmin()) {
            data.getAlumni().remove(target);
            save();
        }
    }

    @Override
    public synchronized void updateProfile(String username, String occupation, String company) {
        Alumni a = find(username);
        if (a != null) {
            if (occupation != null) a.setOccupation(occupation.trim());
            if (company != null) a.setCompany(company.trim());
            save();
        }
    }

    @Override
    public synchronized List<Event> events() {
        return new ArrayList<Event>(data.getEvents());
    }

    @Override
    public synchronized List<Announcement> announcements() {
        return new ArrayList<Announcement>(data.getAnnouncements());
    }

    @Override
    public synchronized void addEvent(String title, String date, String location) {
        if (title != null && !title.trim().isEmpty()) {
            data.getEvents().add(0, new Event(title.trim(), date != null ? date.trim() : "", location != null ? location.trim() : ""));
            save();
        }
    }

    @Override
    public synchronized void addAnnouncement(String title, String body) {
        if (title != null && !title.trim().isEmpty()) {
            data.getAnnouncements().add(0, new Announcement(title.trim(), java.time.LocalDate.now().toString(), body != null ? body.trim() : ""));
            save();
        }
    }
}

