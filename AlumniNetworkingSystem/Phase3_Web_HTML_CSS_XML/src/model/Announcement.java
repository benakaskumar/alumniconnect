package model;

public class Announcement {
    private final String title, date, body;
    public Announcement(String title, String date, String body) { this.title = title; this.date = date; this.body = body; }
    public String getTitle() { return title; }
    public String getDate() { return date; }
    public String getBody() { return body; }
}
