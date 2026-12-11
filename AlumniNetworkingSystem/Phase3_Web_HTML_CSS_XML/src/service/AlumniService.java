package service;

import exception.*;
import model.*;
import storage.XmlStore;
import java.time.LocalDate;
import java.util.*;

/** Business logic. Data lives in collections and is persisted to XML after every change. */
public class AlumniService implements AlumniOperations {
    private final XmlStore store;
    private NetworkData data;

    public AlumniService(XmlStore store) {
        this.store = store;
        try {
            if (store.exists()) data = store.load(); else { data = seed(); store.save(data); }
            System.out.println("alumni.xml schema valid: " + store.validate());
        } catch (Exception e) { throw new IllegalStateException("Cannot load XML data", e); }
    }

    private void save() { try { store.save(data); } catch (Exception e) { throw new IllegalStateException(e); } }

    private static NetworkData seed() {
        NetworkData d = new NetworkData();
        String demo = PasswordUtil.hash("Demo@1234");
        d.getAlumni().add(new Alumni("admin", PasswordUtil.hash("Admin@123"), "Placement Cell Officer", "admin@college.edu", 2000, "Admin", "Head of Alumni Relations", "College Administration", true, true));
        String[][] p = {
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
            {"deepak_p", "Deepak Patel", "2023", "BCA", "AI Research Associate", "IISc Hub, Bengaluru", "0"}};
        for (String[] a : p)
            d.getAlumni().add(new Alumni(a[0], demo, a[1], a[0] + "@mail.com", Integer.parseInt(a[2]), a[3], a[4], a[5], a[6].equals("1"), false));
        d.getEvents().add(new Event("Annual Alumni Homecoming & Gala Dinner 2026", "2026-12-20", "Main Campus Amphitheatre"));
        d.getEvents().add(new Event("Tech Panel: Generative AI & LLMs in Production", "2026-11-15", "Virtual (Google Meet)"));
        d.getEvents().add(new Event("Startup Pitch Sprint & Venture Mentorship", "2026-11-28", "Campus Innovation Hub"));
        d.getEvents().add(new Event("Global Alumni Mentorship Day & Mock Interviews", "2026-12-05", "Online & Seminar Hall 2"));
        d.getEvents().add(new Event("Women in Tech Leadership Roundtable", "2026-12-12", "Online Webinar"));
        d.getEvents().add(new Event("10-Year Milestone Reunion: Batch of 2016", "2026-12-27", "College Heritage Banquet Hall"));
        d.getAnnouncements().add(new Announcement("Annual Alumni Meet 2026 Registrations Open", "2026-10-15", "Join us back on campus for grand batch reunions, department tours, and celebratory dinner."));
        d.getAnnouncements().add(new Announcement("Final Year Student Mentorship Drive 2026", "2026-10-22", "Alumni with 2+ years of industry experience are invited to mentor final year students."));
        d.getAnnouncements().add(new Announcement("Campus Placement Alumni Referral Channel Launched", "2026-10-28", "Alumni can now post direct hiring referrals and opening links through the placement cell."));
        d.getAnnouncements().add(new Announcement("Digital Library & IEEE Research Access for Alumni", "2026-11-01", "All verified alumni now receive complimentary off-campus digital library access."));
        return d;
    }

    public synchronized void register(String username, String name, String password, String email, String year,
                                      String department, String occupation, String company) throws InvalidAlumniException {
        Validation.validate(username, name, password, email, year);
        if (find(username.trim()) != null) throw new InvalidAlumniException("That username is already taken.");
        data.getAlumni().add(new Alumni(username.trim(), PasswordUtil.hash(password), name.trim(), email.trim(),
                Validation.parseYear(year), department, occupation, company, false, false));
        save();
    }
    public synchronized Alumni login(String username, String password) throws InvalidAlumniException {
        Alumni a = username == null ? null : find(username.trim());
        if (a == null || password == null || !a.getPasswordHash().equals(PasswordUtil.hash(password))) throw new InvalidAlumniException("Username or password is incorrect.");
        if (!a.isVerified()) throw new InvalidAlumniException("Your registration is awaiting administrator verification.");
        return a;
    }
    public synchronized Alumni find(String username) {
        for (Alumni a : data.getAlumni()) if (a.getUsername().equalsIgnoreCase(username)) return a;
        return null;
    }
    public synchronized List<Alumni> search(String keyword, String year) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        List<Alumni> out = new ArrayList<Alumni>();
        for (Alumni a : data.getAlumni()) {
            if (a.isAdmin() || !a.isVerified()) continue;
            if (year != null && !year.isEmpty() && !String.valueOf(a.getGraduationYear()).equals(year)) continue;
            String hay = (a.getName() + a.getCompany() + a.getOccupation() + a.getDepartment()).toLowerCase();
            if (k.isEmpty() || hay.contains(k)) out.add(a);
        }
        return out;
    }
    public synchronized List<Alumni> pending() {
        List<Alumni> out = new ArrayList<Alumni>();
        for (Alumni a : data.getAlumni()) if (!a.isVerified()) out.add(a);
        return out;
    }
    public synchronized List<Alumni> everyone() {
        List<Alumni> out = new ArrayList<Alumni>();
        for (Alumni a : data.getAlumni()) if (!a.isAdmin()) out.add(a);
        return out;
    }
    public synchronized void verify(String username) { Alumni a = find(username); if (a != null) { a.setVerified(true); save(); } }
    public synchronized void delete(String username) {
        Alumni a = find(username);
        if (a != null && !a.isAdmin()) { data.getAlumni().remove(a); save(); }
    }
    public synchronized void updateProfile(String username, String occupation, String company) {
        Alumni a = find(username);
        if (a != null) { a.setOccupation(occupation); a.setCompany(company); save(); }
    }
    public synchronized List<Event> events() { return new ArrayList<Event>(data.getEvents()); }
    public synchronized List<Announcement> announcements() { return new ArrayList<Announcement>(data.getAnnouncements()); }
    public synchronized void addEvent(String t, String d, String l) { data.getEvents().add(new Event(t, d, l)); save(); }
    public synchronized void addAnnouncement(String t, String b) {
        data.getAnnouncements().add(0, new Announcement(t, LocalDate.now().toString(), b)); save();
    }
}
