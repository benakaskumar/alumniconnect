package service;

import exception.InvalidAlumniException;
import model.Alumni;
import model.Announcement;
import model.Event;
import java.util.List;

/**
 * Interface defining all business operations for the College Alumni Networking System.
 */
public interface AlumniOperations {
    void register(String username, String name, String password, String email, String year,
                  String department, String occupation, String company) throws InvalidAlumniException;

    Alumni login(String username, String password) throws InvalidAlumniException;

    Alumni find(String username);

    List<Alumni> search(String keyword, String year);

    List<Alumni> getBatchmates(int graduationYear);

    List<Alumni> pending();

    List<Alumni> everyone();

    void verify(String username);

    void delete(String username);

    void updateProfile(String username, String occupation, String company);

    List<Event> events();

    List<Announcement> announcements();

    void addEvent(String title, String date, String location);

    void addAnnouncement(String title, String body);
}

