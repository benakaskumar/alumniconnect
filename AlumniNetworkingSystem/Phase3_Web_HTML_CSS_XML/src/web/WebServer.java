package web;

import exception.InvalidAlumniException;
import model.Alumni;
import service.AlumniOperations;
import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Phase 3: lightweight web server built into the JDK (no external libraries needed). */
public class WebServer {
    private final AlumniOperations service;
    private final File webDir;
    private final Map<String, String> sessions = new ConcurrentHashMap<String, String>();

    public WebServer(AlumniOperations service, File webDir) { this.service = service; this.webDir = webDir; }

    public void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", new HttpHandler() {
            public void handle(HttpExchange ex) throws IOException {
                try { route(ex); } catch (Exception e) { e.printStackTrace(); send(ex, 500, "<h1>Server error</h1>"); }
            }
        });
        server.start();
        System.out.println("Alumni Networking System running at http://localhost:" + port + "  (Ctrl+C to stop)");
    }

    private void route(HttpExchange ex) throws Exception {
        String path = ex.getRequestURI().getPath();
        boolean post = ex.getRequestMethod().equals("POST");
        if (path.startsWith("/css/")) { staticFile(ex, path); return; }
        Map<String, String> q = parse(ex.getRequestURI().getRawQuery());
        Map<String, String> f = post ? parse(new String(readAll(ex.getRequestBody()), StandardCharsets.UTF_8)) : new HashMap<String, String>();
        Alumni me = user(ex);
        boolean isAdmin = me != null && me.isAdmin();

        if (path.equals("/")) send(ex, 200, Page.layout("Home", me, Page.home(me, service.announcements(), service.search("", ""), service.events().size()), q));
        else if (path.equals("/directory")) send(ex, 200, Page.layout("Directory", me,
                Page.directory(service.search(q.get("q"), q.get("year")), service.search("", ""), q.get("q"), q.get("year")), q));
        else if (path.equals("/events")) send(ex, 200, Page.layout("Events", me, Page.events(service.events()), q));
        else if (path.equals("/batchmates") || path.equals("/mentorship")) {
            String yearParam = q.get("year");
            if (yearParam == null && me != null && me.getGraduationYear() > 0) {
                yearParam = String.valueOf(me.getGraduationYear());
            }
            List<Alumni> batchmates = service.search(q.get("q"), yearParam != null ? yearParam : "");
            List<Alumni> allVerified = service.search("", "");
            send(ex, 200, Page.layout("Mentorship & Batch", me, Page.mentorship(me, batchmates, allVerified, yearParam), q));
        }
        else if (path.equals("/register") && !post) send(ex, 200, Page.layout("Register", me, Page.register(), q));
        else if (path.equals("/register")) {
            try {
                service.register(g(f, "username"), g(f, "name"), g(f, "password"), g(f, "email"), g(f, "year"), g(f, "department"), g(f, "occupation"), g(f, "company"));
                redirect(ex, "/login?msg=" + enc("Registered. An administrator will verify your account, then you can log in."), null);
            } catch (InvalidAlumniException e) { redirect(ex, "/register?err=" + enc(e.getMessage()), null); }
        }
        else if (path.equals("/login") && !post) send(ex, 200, Page.layout("Log in", me, Page.login(), q));
        else if (path.equals("/login")) {
            try {
                Alumni a = service.login(g(f, "username"), g(f, "password"));
                String sid = UUID.randomUUID().toString();
                sessions.put(sid, a.getUsername());
                redirect(ex, a.isAdmin() ? "/admin" : "/directory", "sid=" + sid + "; Path=/; HttpOnly");
            } catch (InvalidAlumniException e) { redirect(ex, "/login?err=" + enc(e.getMessage()), null); }
        }
        else if (path.equals("/logout")) {
            String sid = cookie(ex); if (sid != null) sessions.remove(sid);
            redirect(ex, "/?msg=" + enc("You have been logged out."), "sid=; Path=/; Max-Age=0");
        }
        else if (path.equals("/profile") && me == null) redirect(ex, "/login?err=" + enc("Please log in first."), null);
        else if (path.equals("/profile") && !post) send(ex, 200, Page.layout("Profile", me, Page.profile(me), q));
        else if (path.equals("/profile")) { service.updateProfile(me.getUsername(), g(f, "occupation"), g(f, "company")); redirect(ex, "/profile?msg=" + enc("Profile saved."), null); }
        else if (path.startsWith("/admin") && !isAdmin) redirect(ex, "/login?err=" + enc("Administrator access only."), null);
        else if (path.equals("/admin")) send(ex, 200, Page.layout("Admin", me, Page.admin(service.pending(), service.everyone()), q));
        else if (path.equals("/admin/verify") && post) { service.verify(g(f, "username")); redirect(ex, "/admin?msg=" + enc("User verified."), null); }
        else if (path.equals("/admin/delete") && post) { service.delete(g(f, "username")); redirect(ex, "/admin?msg=" + enc("Record removed."), null); }
        else if (path.equals("/admin/announce") && post) { service.addAnnouncement(g(f, "title"), g(f, "body")); redirect(ex, "/admin?msg=" + enc("Announcement published."), null); }
        else if (path.equals("/admin/event") && post) { service.addEvent(g(f, "title"), g(f, "date"), g(f, "location")); redirect(ex, "/admin?msg=" + enc("Event added."), null); }
        else send(ex, 404, Page.layout("Not found", me, "<h2>Page not found</h2><p><a href=\"/\">Back to home</a></p>", q));
    }

    private Alumni user(HttpExchange ex) {
        String sid = cookie(ex), u = sid == null ? null : sessions.get(sid);
        return u == null ? null : service.find(u);
    }
    private String cookie(HttpExchange ex) {
        String c = ex.getRequestHeaders().getFirst("Cookie");
        if (c == null) return null;
        for (String part : c.split(";")) { part = part.trim(); if (part.startsWith("sid=")) return part.substring(4); }
        return null;
    }
    private static String g(Map<String, String> m, String k) { String v = m.get(k); return v == null ? "" : v; }
    private static String enc(String s) { try { return URLEncoder.encode(s, "UTF-8"); } catch (Exception e) { return s; } }
    private static Map<String, String> parse(String s) {
        Map<String, String> m = new HashMap<String, String>();
        if (s == null || s.isEmpty()) return m;
        for (String kv : s.split("&")) {
            int i = kv.indexOf('=');
            try { m.put(URLDecoder.decode(i < 0 ? kv : kv.substring(0, i), "UTF-8"), i < 0 ? "" : URLDecoder.decode(kv.substring(i + 1), "UTF-8")); }
            catch (Exception e) { /* skip malformed pair */ }
        }
        return m;
    }
    private static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream o = new ByteArrayOutputStream(); byte[] b = new byte[4096]; int n;
        while ((n = in.read(b)) > 0) o.write(b, 0, n);
        return o.toByteArray();
    }
    private void send(HttpExchange ex, int code, String html) throws IOException {
        byte[] b = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        ex.sendResponseHeaders(code, b.length);
        OutputStream o = ex.getResponseBody(); o.write(b); o.close();
    }
    private void redirect(HttpExchange ex, String to, String setCookie) throws IOException {
        if (setCookie != null) ex.getResponseHeaders().add("Set-Cookie", setCookie);
        ex.getResponseHeaders().set("Location", to);
        ex.sendResponseHeaders(303, -1);
        ex.close();
    }
    private void staticFile(HttpExchange ex, String path) throws IOException {
        File f = new File(webDir, path.substring(1));
        if (path.contains("..") || !f.isFile()) { send(ex, 404, "Not found"); return; }
        byte[] b = Files.readAllBytes(f.toPath());
        ex.getResponseHeaders().set("Content-Type", "text/css; charset=UTF-8");
        ex.sendResponseHeaders(200, b.length);
        OutputStream o = ex.getResponseBody(); o.write(b); o.close();
    }
}
