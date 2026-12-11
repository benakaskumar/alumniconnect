package model;

import java.util.ArrayList;
import java.util.List;

/** Everything stored in alumni.xml, held in memory as collections. */
public class NetworkData {
    private final List<Alumni> alumni = new ArrayList<Alumni>();
    private final List<Event> events = new ArrayList<Event>();
    private final List<Announcement> announcements = new ArrayList<Announcement>();
    public List<Alumni> getAlumni() { return alumni; }
    public List<Event> getEvents() { return events; }
    public List<Announcement> getAnnouncements() { return announcements; }
}
