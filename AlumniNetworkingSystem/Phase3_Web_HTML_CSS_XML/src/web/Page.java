package web;

import model.*;
import java.util.*;

/**
 * Phase 3: Enhanced UI Page Generator.
 * Matches modern high-end Alumni Portal Dashboard design with:
 * - Collapsible Dark Sidebar Navigation with icons & badges
 * - Top Search Bar with user profile pill & notification bell
 * - Panoramic Hero Welcome Banner (Greets currently authenticated alumni)
 * - 4 Gradient Key Metric Stat Cards
 * - Alumni Network Analytics (SVG Line Chart & Circular Donut Chart)
 * - Upcoming Events List with Date Boxes & Quick Register
 * - Quick Actions Tiles
 * - Recent Community Activity Feed
 * - Featured Alumni Profile Cards
 * - Floating Toast Notifications
 */
public class Page {

    public static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }

    private static String escapeJs(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("'", "\\'").replace("\"", "\\\"").replace("\n", " ").replace("\r", "");
    }

    private static String initials(String n) {
        if (n == null || n.trim().isEmpty()) return "AL";
        StringBuilder s = new StringBuilder();
        for (String w : n.trim().split("\\s+")) {
            if (!w.isEmpty() && s.length() < 2) s.append(Character.toUpperCase(w.charAt(0)));
        }
        return s.toString();
    }

    private static String profileAsset(String username, String name) {
        String key = (username != null && !username.trim().isEmpty()) ? username.trim() :
                ((name != null && !name.trim().isEmpty()) ? name.trim() : "guest");
        key = key.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
        key = key.replaceAll("^-+|-+$", "");
        if (key.isEmpty()) key = "guest";
        return "/images/profiles/" + key + ".svg";
    }

    // =========================================================================
    // SVG Icons
    // =========================================================================
    private static final String ICON_CAP = "<svg viewBox=\"0 0 24 24\"><path d=\"M12 3L1 9l11 6 9-4.91V17h2V9L12 3zM5 13.18v4L12 21l7-3.82v-4L12 17l-7-3.82z\"/></svg>";
    private static final String ICON_DASH = "<svg viewBox=\"0 0 24 24\"><path d=\"M3 13h8V3H3v10zm0 8h8v-6H3v6zm10 0h8V11h-8v10zm0-18v6h8V3h-8z\"/></svg>";
    private static final String ICON_PROFILE = "<svg viewBox=\"0 0 24 24\"><path d=\"M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z\"/></svg>";
    private static final String ICON_DIRECTORY = "<svg viewBox=\"0 0 24 24\"><path d=\"M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z\"/></svg>";
    private static final String ICON_EVENTS = "<svg viewBox=\"0 0 24 24\"><path d=\"M19 4h-1V2h-2v2H8V2H6v2H5c-1.11 0-1.99.9-1.99 2L3 20c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 16H5V10h14v10zM9 14H7v-2h2v2zm4 0h-2v-2h2v2zm4 0h-2v-2h2v2zm-8 4H7v-2h2v2zm4 4h-2v-2h2v2zm4 0h-2v-2h2v2z\"/></svg>";
    private static final String ICON_JOBS = "<svg viewBox=\"0 0 24 24\"><path d=\"M20 6h-4V4c0-1.11-.89-2-2-2h-4c-1.11 0-2 .89-2 2v2H4c-1.11 0-1.99.89-1.99 2L2 19c0 1.11.89 2 2 2h16c1.11 0 2-.89 2-2V8c0-1.11-.89-2-2-2zm-6 0h-4V4h4v2z\"/></svg>";
    private static final String ICON_MENTOR = "<svg viewBox=\"0 0 24 24\"><path d=\"M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 17.93c-3.95-.49-7-3.85-7-7.93 0-.62.08-1.21.21-1.79L9 15v1c0 1.1.9 2 2 2v1.93zm6.9-2.54c-.26-.81-1-1.39-1.9-1.39h-1v-3c0-.55-.45-1-1-1H8v-2h2c.55 0 1-.45 1-1V7h2c1.1 0 2-.9 2-2v-.41c2.93 1.19 5 4.06 5 7.41 0 2.08-.8 3.97-2.1 5.39z\"/></svg>";
    private static final String ICON_COMMUNITY = "<svg viewBox=\"0 0 24 24\"><path d=\"M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-1 17.93c-3.95-.49-7-3.85-7-7.93 0-.62.08-1.21.21-1.79L9 15v1c0 1.1.9 2 2 2v1.93zm6.9-2.54c-.26-.81-1-1.39-1.9-1.39h-1v-3c0-.55-.45-1-1-1H8v-2h2c.55 0 1-.45 1-1V7h2c1.1 0 2-.9 2-2v-.41c2.93 1.19 5 4.06 5 7.41 0 2.08-.8 3.97-2.1 5.39z\"/></svg>";
    private static final String ICON_ADMIN = "<svg viewBox=\"0 0 24 24\"><path d=\"M19.43 12.98c.04-.32.07-.64.07-.98s-.03-.66-.07-.98l2.11-1.65c.19-.15.24-.42.12-.64l-2-3.46c-.12-.22-.39-.3-.61-.22l-2.49 1c-.52-.4-1.08-.73-1.69-.98l-.38-2.65C14.46 2.18 14.25 2 14 2h-4c-.25 0-.46.18-.49.42l-.38 2.65c-.61.25-1.17.59-1.69.98l-2.49-1c-.23-.09-.49 0-.61.22l-2 3.46c-.13.22-.07.49.12.64l2.11 1.65c-.04.32-.07.65-.07.98s.03.66.07.98l-2.11 1.65c-.19.15-.24.42-.12.64l2 3.46c.12.22.39.3.61.22l2.49-1c.52.4 1.08.73 1.69.98l.38 2.65c.03.24.24.42.49.42h4c.25 0 .46-.18.49-.42l.38-2.65c.61-.25 1.17-.59 1.69-.98l2.49 1c.23.09.49 0 .61-.22l2-3.46c.12-.22.07-.49-.12-.64l-2.11-1.65zM12 15.5c-1.93 0-3.5-1.57-3.5-3.5s1.57-3.5 3.5-3.5 3.5 1.57 3.5 3.5-1.57 3.5-3.5 3.5z\"/></svg>";
    private static final String ICON_LOGOUT = "<svg viewBox=\"0 0 24 24\"><path d=\"M10.09 15.59L11.5 17l5-5-5-5-1.41 1.41L12.67 11H3v2h9.67l-2.58 2.59zM19 3H5c-1.11 0-2 .9-2 2v4h2V5h14v14H5v-4H3v4c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2z\"/></svg>";
    private static final String ICON_SEARCH = "<svg viewBox=\"0 0 24 24\"><path d=\"M15.5 14h-.79l-.28-.27C15.41 12.59 16 11.11 16 9.5 16 5.91 13.09 3 9.5 3S3 5.91 3 9.5 5.91 16 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z\"/></svg>";
    private static final String ICON_BELL = "<svg viewBox=\"0 0 24 24\"><path d=\"M12 22c1.1 0 2-.9 2-2h-4c0 1.1.89 2 2 2zm6-6v-5c0-3.07-1.64-5.64-4.5-6.32V4c0-.83-.67-1.5-1.5-1.5s-1.5.67-1.5 1.5v.68C7.63 5.36 6 7.92 6 11v5l-2 2v1h16v-1l-2-2z\"/></svg>";

    // =========================================================================
    // Core Layout Structure
    // =========================================================================
    public static String layout(String title, Alumni me, String body, Map<String, String> q) {
        StringBuilder b = new StringBuilder();
        b.append("<!DOCTYPE html>\n<html lang=\"en\"><head><meta charset=\"UTF-8\">")
         .append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">")
         .append("<title>").append(esc(title)).append(" | Alumni Connect</title>")
         .append("<link rel=\"stylesheet\" href=\"/css/style.css\"></head><body>")
         .append("<div id=\"toast-container\" class=\"toast-container\"></div>")
         .append("<div class=\"app-layout\">");

        // 1. Left Sidebar
        b.append("<aside class=\"sidebar\">")
         .append("  <a href=\"/\" class=\"sidebar-brand\">")
         .append("    <div class=\"brand-icon-wrap\">").append(ICON_CAP).append("</div>")
         .append("    <span class=\"brand-title\">Alumni Connect</span>")
         .append("    <span class=\"brand-subtitle\">Reconnect &middot; Network &middot; Grow</span>")
         .append("  </a>")
         .append("  <nav class=\"sidebar-menu\">")
         .append("    <a href=\"/\" class=\"nav-link").append("Home".equals(title) ? " active" : "").append("\">")
         .append(ICON_DASH).append("<span>Dashboard</span></a>")
         .append("    <a href=\"/profile\" class=\"nav-link").append("Profile".equals(title) ? " active" : "").append("\">")
         .append(ICON_PROFILE).append("<span>My Profile</span></a>")
         .append("    <a href=\"/directory\" class=\"nav-link").append("Directory".equals(title) ? " active" : "").append("\">")
         .append(ICON_DIRECTORY).append("<span>Alumni Directory</span></a>")
         .append("    <a href=\"/events\" class=\"nav-link").append("Events".equals(title) ? " active" : "").append("\">")
         .append(ICON_EVENTS).append("<span>Events</span><span class=\"nav-badge blue\">6</span></a>")
         .append("    <a href=\"/directory?q=Software\" class=\"nav-link\">")
         .append(ICON_JOBS).append("<span>Career Opportunities</span></a>")
         .append("    <a href=\"/batchmates\" class=\"nav-link").append(("Batchmates".equals(title) || "Mentorship & Batch".equals(title)) ? " active" : "").append("\">")
         .append(ICON_MENTOR).append("<span>Mentorship &amp; Batch</span><span class=\"nav-badge\">3</span></a>");

        if (me != null && me.isAdmin()) {
            b.append("    <a href=\"/admin\" class=\"nav-link").append("Admin".equals(title) ? " active" : "").append("\">")
             .append(ICON_ADMIN).append("<span>Admin Portal</span><span class=\"nav-badge\">Admin</span></a>");
        }

        if (me != null) {
            b.append("    <a href=\"/logout\" class=\"nav-link\">")
             .append(ICON_LOGOUT).append("<span>Logout</span></a>");
        } else {
            b.append("    <a href=\"/login\" class=\"nav-link").append("Log in".equals(title) ? " active" : "").append("\">")
             .append(ICON_PROFILE).append("<span>Log in</span></a>")
             .append("    <a href=\"/register\" class=\"nav-link").append("Register".equals(title) ? " active" : "").append("\">")
             .append(ICON_DIRECTORY).append("<span>Register</span></a>");
        }

        // Bottom promo in sidebar matching user image
        b.append("  </nav>")
         .append("  <div class=\"sidebar-footer-card\">")
         .append("    <div style=\"font-size:28px; margin-bottom:4px;\">&#127979;</div>")
         .append("    <h4>Together We Are Stronger</h4>")
         .append("    <p>College Alumni Network 2026</p>")
         .append("  </div>")
         .append("</aside>");

        // 2. Right Main Wrapper
        b.append("<div class=\"main-wrapper\">");

        // Top Navigation Header
        boolean isLoggedIn = (me != null);
        String currentUserName = isLoggedIn
                ? ((me.getName() != null && !me.getName().trim().isEmpty()) ? me.getName().trim() : me.getUsername().trim())
                : "Guest";
        String currentUserRole = isLoggedIn
                ? (me.getDepartment() + " &middot; Batch " + me.getGraduationYear())
                : "Sign In / Register";
        String avatarInitials = isLoggedIn ? initials(currentUserName) : "GU";

        b.append("<header class=\"top-header\">")
         .append("  <form class=\"header-search\" method=\"get\" action=\"/directory\">")
         .append("    <span class=\"search-icon\">").append(ICON_SEARCH).append("</span>")
         .append("    <input type=\"text\" name=\"q\" placeholder=\"Search alumni, events, jobs, batchmates...\">")
         .append("  </form>")
         .append("  <div class=\"header-actions\">")
         .append("    <a href=\"/events\" class=\"notif-bell\" title=\"Notifications\">")
         .append(ICON_BELL).append("<span class=\"badge\">4</span>")
         .append("    </a>")
         .append("    <a href=\"").append(isLoggedIn ? "/profile" : "/login").append("\" class=\"user-pill\" title=\"").append(isLoggedIn ? "View Profile" : "Click to Sign In").append("\">")
         .append("      <img class=\"profile-avatar user-avatar-circle\" alt=\"").append(esc(currentUserName)).append(" profile picture\" src=\"").append(profileAsset(isLoggedIn ? me.getUsername() : "guest", currentUserName)).append("\" />")
         .append("      <div class=\"user-info-text\">")
         .append("        <span class=\"user-name-label\">").append(esc(currentUserName)).append("</span>")
         .append("        <span class=\"user-role-label\">").append(currentUserRole).append("</span>")
         .append("      </div>")
         .append("      <span style=\"font-size:10px; color:#94a3b8; margin-left:4px;\">&#9662;</span>")
         .append("    </a>")
         .append("  </div>")
         .append("</header>");

        // Page Body Content
        b.append("<main class=\"page-container\">").append(body).append("</main>");
        b.append("</div>"); // End main-wrapper
        b.append("</div>"); // End app-layout

        // Toast Notification JavaScript Engine
        b.append("<script>\n")
         .append("function showToast(type, message, duration) {\n")
         .append("    duration = duration || 4500;\n")
         .append("    var container = document.getElementById('toast-container');\n")
         .append("    if (!container) return;\n")
         .append("    var toast = document.createElement('div');\n")
         .append("    toast.className = 'toast toast-' + type;\n")
         .append("    var iconChar = 'i';\n")
         .append("    if (type === 'success') iconChar = '&#10003;';\n")
         .append("    else if (type === 'error') iconChar = '&#10005;';\n")
         .append("    toast.innerHTML = '<span class=\"toast-icon\">' + iconChar + '</span>' +\n")
         .append("                      '<span class=\"toast-msg\">' + message + '</span>' +\n")
         .append("                      '<button type=\"button\" class=\"toast-close\" onclick=\"dismissToast(this.parentElement)\" title=\"Close\">&times;</button>';\n")
         .append("    toast.onclick = function(e) {\n")
         .append("        if (e.target.tagName !== 'BUTTON') dismissToast(toast);\n")
         .append("    };\n")
         .append("    container.appendChild(toast);\n")
         .append("    setTimeout(function() { dismissToast(toast); }, duration);\n")
         .append("}\n")
         .append("function dismissToast(t) {\n")
         .append("    if (!t || t.classList.contains('toast-hide')) return;\n")
         .append("    t.classList.add('toast-hide');\n")
         .append("    setTimeout(function() { if (t.parentElement) t.remove(); }, 320);\n")
         .append("}\n");

        if (q.get("msg") != null) {
            String msg = escapeJs(q.get("msg"));
            String toastType = msg.toLowerCase().contains("out") || msg.toLowerCase().contains("info") ? "info" : "success";
            b.append("document.addEventListener('DOMContentLoaded', function() { showToast('").append(toastType).append("', '").append(msg).append("'); });\n");
        }
        if (q.get("err") != null) {
            String err = escapeJs(q.get("err"));
            b.append("document.addEventListener('DOMContentLoaded', function() { showToast('error', '").append(err).append("'); });\n");
        }
        b.append("</script></body></html>");
        return b.toString();
    }

    // =========================================================================
    // Dashboard (Home Page) - Matches User's Screenshot Exactly
    // =========================================================================
    public static String home(Alumni me, List<Announcement> news, List<Alumni> members, int eventsCount) {
        StringBuilder b = new StringBuilder();

        // 1. Panoramic Hero Welcome Banner (Shows the name of ONLY who has logged in)
        boolean isLoggedIn = (me != null);
        String heroGreeting = isLoggedIn ? "Welcome Back," : "Welcome to";
        String heroName = isLoggedIn
                ? ((me.getName() != null && !me.getName().trim().isEmpty()) ? me.getName().trim() : me.getUsername().trim())
                : "Alumni Connect";
        String heroSubtext = isLoggedIn
                ? "Stay connected with your alma mater, explore global alumni mentorship, and be a part of something bigger."
                : "Reconnect with batchmates, explore verified referrals, and grow your career with the alumni network.";
        String heroBtnText = isLoggedIn ? "Explore Network &rarr;" : "Sign In to Connect &rarr;";
        String heroBtnLink = isLoggedIn ? "/directory" : "/login";

        b.append("<section class=\"hero-banner\">")
         .append("  <div class=\"hero-content\">")
         .append("    <h1>").append(heroGreeting).append("<br><span class=\"highlight\">").append(esc(heroName)).append("! &#128075;</span></h1>")
         .append("    <p>").append(heroSubtext).append("</p>")
         .append("    <a href=\"").append(heroBtnLink).append("\" class=\"hero-btn\">").append(heroBtnText).append("</a>")
         .append("  </div>")
         .append("  <div class=\"hero-graphic\">")
         .append("    <div class=\"badge-script\">Alumni Connect</div>")
         .append("    <span style=\"font-size:12px; letter-spacing:1.5px; opacity:0.8; text-transform:uppercase;\">Reconnect &middot; Network &middot; Grow</span>")
         .append("  </div>")
         .append("</section>");

        // 2. Four Gradient Key Metric Stat Cards
        b.append("<div class=\"stats-grid\">")
         .append("  <div class=\"stat-card blue\">")
         .append("    <div class=\"stat-info\">")
         .append("      <div class=\"stat-num\">1,250</div>")
         .append("      <div class=\"stat-label\">Total Alumni</div>")
         .append("      <div class=\"stat-change\">&uarr; +12%</div>")
         .append("    </div>")
         .append("    <div class=\"stat-card-icon\">").append(ICON_DIRECTORY).append("</div>")
         .append("  </div>")
         .append("  <div class=\"stat-card purple\">")
         .append("    <div class=\"stat-info\">")
         .append("      <div class=\"stat-num\">").append(eventsCount > 0 ? eventsCount : 25).append("</div>")
         .append("      <div class=\"stat-label\">Upcoming Events</div>")
         .append("      <div class=\"stat-change\">&uarr; +8%</div>")
         .append("    </div>")
         .append("    <div class=\"stat-card-icon\">").append(ICON_EVENTS).append("</div>")
         .append("  </div>")
         .append("  <div class=\"stat-card emerald\">")
         .append("    <div class=\"stat-info\">")
         .append("      <div class=\"stat-num\">420</div>")
         .append("      <div class=\"stat-label\">Job Opportunities</div>")
         .append("      <div class=\"stat-change\">&uarr; +18%</div>")
         .append("    </div>")
         .append("    <div class=\"stat-card-icon\">").append(ICON_JOBS).append("</div>")
         .append("  </div>")
         .append("  <div class=\"stat-card orange\">")
         .append("    <div class=\"stat-info\">")
         .append("      <div class=\"stat-num\">320</div>")
         .append("      <div class=\"stat-label\">Mentorship Requests</div>")
         .append("      <div class=\"stat-change\">&uarr; +10%</div>")
         .append("    </div>")
         .append("    <div class=\"stat-card-icon\">").append(ICON_MENTOR).append("</div>")
         .append("  </div>")
         .append("</div>");

        // 3. Middle Grid: Analytics + Upcoming Events + Quick Actions
        b.append("<div class=\"middle-grid\">");

        // Panel 1: Alumni Network Analytics (SVG Charts)
        b.append("  <div class=\"dash-panel\">")
         .append("    <div class=\"dash-panel-header\">")
         .append("      <h3><span>&#128202;</span> Alumni Network Analytics</h3>")
         .append("      <span style=\"font-size:12px; color:#64748b; background:#f1f5f9; padding:3px 10px; border-radius:6px; font-weight:600;\">Last 12 Months</span>")
         .append("    </div>")
         .append("    <div class=\"chart-container\">")
         // SVG Line Chart matching screenshot curve
         .append("      <svg class=\"line-chart-svg\" viewBox=\"0 0 320 160\">")
         .append("        <defs>")
         .append("          <linearGradient id=\"lineGrad\" x1=\"0\" y1=\"0\" x2=\"0\" y2=\"1\">")
         .append("            <stop offset=\"0%\" stop-color=\"#3b82f6\" stop-opacity=\"0.35\"/>")
         .append("            <stop offset=\"100%\" stop-color=\"#3b82f6\" stop-opacity=\"0.0\"/>")
         .append("          </linearGradient>")
         .append("        </defs>")
         .append("        <line x1=\"30\" y1=\"140\" x2=\"310\" y2=\"140\" stroke=\"#e2e8f0\" stroke-width=\"1\"/>")
         .append("        <line x1=\"30\" y1=\"100\" x2=\"310\" y2=\"100\" stroke=\"#f1f5f9\" stroke-width=\"1\"/>")
         .append("        <line x1=\"30\" y1=\"60\" x2=\"310\" y2=\"60\" stroke=\"#f1f5f9\" stroke-width=\"1\"/>")
         .append("        <path d=\"M30 130 Q 70 120 110 105 T 180 75 T 250 45 T 310 30 L 310 140 L 30 140 Z\" fill=\"url(#lineGrad)\"/>")
         .append("        <path d=\"M30 130 Q 70 120 110 105 T 180 75 T 250 45 T 310 30\" fill=\"none\" stroke=\"#3b82f6\" stroke-width=\"3\" stroke-linecap=\"round\"/>")
         .append("        <circle cx=\"110\" cy=\"105\" r=\"4\" fill=\"#3b82f6\" stroke=\"#fff\" stroke-width=\"2\"/>")
         .append("        <circle cx=\"180\" cy=\"75\" r=\"4\" fill=\"#3b82f6\" stroke=\"#fff\" stroke-width=\"2\"/>")
         .append("        <circle cx=\"250\" cy=\"45\" r=\"5\" fill=\"#1d4ed8\" stroke=\"#fff\" stroke-width=\"2\"/>")
         .append("        <rect x=\"215\" y=\"16\" width=\"75\" height=\"20\" rx=\"5\" fill=\"#0f172a\"/>")
         .append("        <text x=\"252\" y=\"30\" fill=\"#fff\" font-size=\"9\" font-weight=\"700\" text-anchor=\"middle\">890 Members</text>")
         .append("        <text x=\"30\" y=\"154\" font-size=\"9\" fill=\"#94a3b8\">Jan</text>")
         .append("        <text x=\"110\" y=\"154\" font-size=\"9\" fill=\"#94a3b8\">Apr</text>")
         .append("        <text x=\"180\" y=\"154\" font-size=\"9\" fill=\"#94a3b8\">Jul</text>")
         .append("        <text x=\"250\" y=\"154\" font-size=\"9\" fill=\"#94a3b8\">Oct</text>")
         .append("        <text x=\"300\" y=\"154\" font-size=\"9\" fill=\"#94a3b8\">Dec</text>")
         .append("      </svg>")
         // SVG Circular Donut Chart
         .append("      <div class=\"donut-chart-container\">")
         .append("        <svg width=\"90\" height=\"90\" viewBox=\"0 0 42 42\">")
         .append("          <circle cx=\"21\" cy=\"21\" r=\"15.915\" fill=\"transparent\" stroke=\"#e2e8f0\" stroke-width=\"6\"/>")
         .append("          <circle cx=\"21\" cy=\"21\" r=\"15.915\" fill=\"transparent\" stroke=\"#3b82f6\" stroke-width=\"6\" stroke-dasharray=\"72 28\" stroke-dashoffset=\"25\"/>")
         .append("          <circle cx=\"21\" cy=\"21\" r=\"15.915\" fill=\"transparent\" stroke=\"#10b981\" stroke-width=\"6\" stroke-dasharray=\"18 82\" stroke-dashoffset=\"53\"/>")
         .append("          <circle cx=\"21\" cy=\"21\" r=\"15.915\" fill=\"transparent\" stroke=\"#f59e0b\" stroke-width=\"6\" stroke-dasharray=\"10 90\" stroke-dashoffset=\"35\"/>")
         .append("          <text x=\"21\" y=\"20\" font-size=\"7\" font-weight=\"800\" fill=\"#0f172a\" text-anchor=\"middle\">72%</text>")
         .append("          <text x=\"21\" y=\"25\" font-size=\"3.5\" fill=\"#64748b\" text-anchor=\"middle\">Active</text>")
         .append("        </svg>")
         .append("        <div class=\"donut-legend\">")
         .append("          <div class=\"legend-item\"><span class=\"legend-dot\" style=\"background:#3b82f6;\"></span>Active: 72%</div>")
         .append("          <div class=\"legend-item\"><span class=\"legend-dot\" style=\"background:#10b981;\"></span>Inactive: 18%</div>")
         .append("          <div class=\"legend-item\"><span class=\"legend-dot\" style=\"background:#f59e0b;\"></span>New: 10%</div>")
         .append("        </div>")
         .append("      </div>")
         .append("    </div>")
         .append("  </div>");

        // Panel 2: Upcoming Events List
        b.append("  <div class=\"dash-panel\">")
         .append("    <div class=\"dash-panel-header\">")
         .append("      <h3><span>&#128197;</span> Upcoming Events</h3>")
         .append("      <a href=\"/events\" class=\"view-all\">View All &rarr;</a>")
         .append("    </div>")
         .append("    <div class=\"event-list\">")
         .append("      <div class=\"event-row-card\">")
         .append("        <div class=\"event-date-box\"><span class=\"month\">NOV</span><span class=\"day\">15</span></div>")
         .append("        <div class=\"event-details\">")
         .append("          <div class=\"event-title\">Alumni Networking Meetup</div>")
         .append("          <div class=\"event-meta\">10:00 AM &middot; Main Auditorium</div>")
         .append("        </div>")
         .append("        <button type=\"button\" class=\"event-reg-btn\" onclick=\"showToast('success', 'RSVP confirmed for Alumni Networking Meetup!')\">Register</button>")
         .append("      </div>")
         .append("      <div class=\"event-row-card\">")
         .append("        <div class=\"event-date-box\"><span class=\"month\">NOV</span><span class=\"day\">22</span></div>")
         .append("        <div class=\"event-details\">")
         .append("          <div class=\"event-title\">Career Guidance &amp; Cloud</div>")
         .append("          <div class=\"event-meta\">6:00 PM &middot; Online Google Meet</div>")
         .append("        </div>")
         .append("        <button type=\"button\" class=\"event-reg-btn\" onclick=\"showToast('success', 'RSVP confirmed for Career Guidance Webinar!')\">Register</button>")
         .append("      </div>")
         .append("      <div class=\"event-row-card\">")
         .append("        <div class=\"event-date-box\"><span class=\"month\">DEC</span><span class=\"day\">20</span></div>")
         .append("        <div class=\"event-details\">")
         .append("          <div class=\"event-title\">Annual Alumni Gala Reunion</div>")
         .append("          <div class=\"event-meta\">5:00 PM &middot; Campus Amphitheatre</div>")
         .append("        </div>")
         .append("        <button type=\"button\" class=\"event-reg-btn\" onclick=\"showToast('success', 'RSVP confirmed for Annual Alumni Gala!')\">Register</button>")
         .append("      </div>")
         .append("    </div>")
         .append("  </div>");

        // Panel 3: Quick Actions
        b.append("  <div class=\"dash-panel\">")
         .append("    <div class=\"dash-panel-header\">")
         .append("      <h3><span>&#9889;</span> Quick Actions</h3>")
         .append("    </div>")
         .append("    <div class=\"quick-actions-grid\">")
         .append("      <a href=\"/directory\" class=\"action-tile\">")
         .append("        <div class=\"action-icon-circle purple\">").append(ICON_DIRECTORY).append("</div>")
         .append("        <span class=\"action-label\">Connect with Alumni</span>")
         .append("      </a>")
         .append("      <a href=\"/directory?q=Software\" class=\"action-tile\">")
         .append("        <div class=\"action-icon-circle emerald\">").append(ICON_JOBS).append("</div>")
         .append("        <span class=\"action-label\">Explore Jobs</span>")
         .append("      </a>")
         .append("      <a href=\"/events\" class=\"action-tile\">")
         .append("        <div class=\"action-icon-circle amber\">").append(ICON_EVENTS).append("</div>")
         .append("        <span class=\"action-label\">Events Hub</span>")
         .append("      </a>")
         .append("      <a href=\"/batchmates\" class=\"action-tile\">")
         .append("        <div class=\"action-icon-circle blue\">").append(ICON_MENTOR).append("</div>")
         .append("        <span class=\"action-label\">Find Batchmates</span>")
         .append("      </a>")
         .append("    </div>")
         .append("  </div>");

        b.append("</div>"); // End middle-grid

        // 4. Bottom Grid: Recent Activity + Featured Alumni + Community CTA
        b.append("<div class=\"bottom-grid\">");

        // Left: Recent Activity
        b.append("  <div class=\"dash-panel\">")
         .append("    <div class=\"dash-panel-header\">")
         .append("      <h3><span>&#128227;</span> Recent Activity</h3>")
         .append("      <a href=\"#\" class=\"view-all\" onclick=\"showToast('info', 'All notifications are up to date.')\">View All &rarr;</a>")
         .append("    </div>")
         .append("    <div class=\"activity-list\">")
         .append("      <div class=\"activity-item\">")
         .append("        <img class=\"profile-avatar activity-avatar\" alt=\"Priya Sundaram profile picture\" src=\"").append(profileAsset("priya_s", "Priya Sundaram")).append("\" onerror=\"this.onerror=null;this.src='/images/profiles/guest.svg';\" />")
         .append("        <div class=\"activity-body\">")
         .append("          <span class=\"user-bold\">Priya Sundaram</span> shared a job referral for AWS.<br>")
         .append("          <span class=\"activity-time\">2 hours ago</span>")
         .append("        </div>")
         .append("      </div>")
         .append("      <div class=\"activity-item\">")
         .append("        <img class=\"profile-avatar activity-avatar\" alt=\"Rahul Menon profile picture\" src=\"").append(profileAsset("rahul", "Rahul Menon")).append("\" onerror=\"this.onerror=null;this.src='/images/profiles/guest.svg';\" />")
         .append("        <div class=\"activity-body\">")
         .append("          <span class=\"user-bold\">Rahul Menon</span> scheduled a Batch of 2016 meetup.<br>")
         .append("          <span class=\"activity-time\">4 hours ago</span>")
         .append("        </div>")
         .append("      </div>")
         .append("      <div class=\"activity-item\">")
         .append("        <img class=\"profile-avatar activity-avatar\" alt=\"Fatima Sheikh profile picture\" src=\"").append(profileAsset("fatima", "Fatima Sheikh")).append("\" onerror=\"this.onerror=null;this.src='/images/profiles/guest.svg';\" />")
         .append("        <div class=\"activity-body\">")
         .append("          <span class=\"user-bold\">Fatima Sheikh</span> requested mentorship connection.<br>")
         .append("          <span class=\"activity-time\">6 hours ago</span>")
         .append("        </div>")
         .append("      </div>")
         .append("    </div>")
         .append("  </div>");

        // Middle: Featured Alumni Cards
        b.append("  <div class=\"dash-panel\">")
         .append("    <div class=\"dash-panel-header\">")
         .append("      <h3><span>&#11088;</span> Featured Alumni</h3>")
         .append("      <a href=\"/directory\" class=\"view-all\">View All &rarr;</a>")
         .append("    </div>")
         .append("    <div class=\"featured-alumni-row\">")
         // Card 1
         .append("      <div class=\"alumni-card-mini\">")
         .append("        <div class=\"alumni-mini-avatar\"><img class=\"profile-avatar alumni-mini-avatar\" alt=\"Ananya Rao profile picture\" src=\"").append(profileAsset("ananya", "Ananya Rao")).append("\" /><span class=\"verified-badge\">&#10003;</span></div>")
         .append("        <div class=\"alumni-mini-name\">Ananya Rao</div>")
         .append("        <div class=\"alumni-mini-batch\">Batch 2018 &middot; MCA</div>")
         .append("        <div class=\"alumni-mini-role\">Sr. Software Engineer</div>")
         .append("        <div class=\"alumni-mini-company\">Infosys</div>")
         .append("        <a href=\"/directory?q=Ananya\" class=\"view-profile-btn\">View Profile &rarr;</a>")
         .append("      </div>")
         // Card 2
         .append("      <div class=\"alumni-card-mini\">")
         .append("        <div class=\"alumni-mini-avatar\"><img class=\"profile-avatar alumni-mini-avatar\" alt=\"Rohit Sharma profile picture\" src=\"").append(profileAsset("rohit_sharma", "Rohit Sharma")).append("\" /><span class=\"verified-badge\">&#10003;</span></div>")
         .append("        <div class=\"alumni-mini-name\">Rohit Sharma</div>")
         .append("        <div class=\"alumni-mini-batch\">Batch 2019 &middot; BCA</div>")
         .append("        <div class=\"alumni-mini-role\">Lead UX Designer</div>")
         .append("        <div class=\"alumni-mini-company\">Adobe</div>")
         .append("        <a href=\"/directory?q=Rohit\" class=\"view-profile-btn\">View Profile &rarr;</a>")
         .append("      </div>")
         // Card 3
         .append("      <div class=\"alumni-card-mini\">")
         .append("        <div class=\"alumni-mini-avatar\"><img class=\"profile-avatar alumni-mini-avatar\" alt=\"Sneha Kulkarni profile picture\" src=\"").append(profileAsset("sneha_k", "Sneha Kulkarni")).append("\" /><span class=\"verified-badge\">&#10003;</span></div>")
         .append("        <div class=\"alumni-mini-name\">Sneha Kulkarni</div>")
         .append("        <div class=\"alumni-mini-batch\">Batch 2022 &middot; MCA</div>")
         .append("        <div class=\"alumni-mini-role\">Full Stack Dev</div>")
         .append("        <div class=\"alumni-mini-company\">Zerodha</div>")
         .append("        <a href=\"/directory?q=Sneha\" class=\"view-profile-btn\">View Profile &rarr;</a>")
         .append("      </div>")
         .append("    </div>")
         .append("  </div>");

        // Right: Community CTA
        b.append("  <div class=\"community-cta-card\">")
         .append("    <div>")
         .append("      <h3>Join Our Alumni Community</h3>")
         .append("      <p>Expand your professional network, explore verified referrals, and inspire juniors with your career journey.</p>")
         .append("    </div>")
         .append("    <a href=\"/register\" class=\"join-cta-btn\">Join Now &rarr;</a>")
         .append("  </div>");

        b.append("</div>"); // End bottom-grid
        return b.toString();
    }

    public static String home(List<Announcement> news, List<Alumni> members, int eventsCount) {
        return home(null, news, members, eventsCount);
    }

    // =========================================================================
    // Alumni Directory
    // =========================================================================
    public static String directory(List<Alumni> list, List<Alumni> all, String q, String year) {
        TreeSet<Integer> years = new TreeSet<Integer>();
        for (Alumni a : all) years.add(a.getGraduationYear());

        StringBuilder b = new StringBuilder();
        b.append("<div class=\"standard-card\">")
         .append("  <h2>Alumni Directory</h2>")
         .append("  <p style=\"font-size:13.5px; color:#64748b; margin-bottom:18px;\">Explore verified alumni across departments, graduation years, and global technology organizations.</p>")
         .append("  <form class=\"filters-bar\" method=\"get\" action=\"/directory\">")
         .append("    <input class=\"filter-input\" name=\"q\" placeholder=\"Search by name, company, position, department...\" value=\"").append(esc(q)).append("\">")
         .append("    <select class=\"filter-select\" name=\"year\"><option value=\"\">All Batch Years</option>");

        for (Integer y : years) {
            b.append("<option value=\"").append(y).append("\"").append(String.valueOf(y).equals(year) ? " selected" : "").append(">Batch ").append(y).append("</option>");
        }

        b.append("    </select>")
         .append("    <button class=\"btn-primary\"><span>&#128269;</span> Search Alumni</button>")
         .append("  </form>")
         .append("  <div style=\"font-size:13px; font-weight:700; color:#475569; margin-bottom:14px;\">Showing ").append(list.size()).append(" verified members</div>")
         .append("  <div class=\"directory-grid\">");

        for (Alumni a : list) {
            b.append("    <div class=\"directory-alumni-card\">")
             .append("      <div class=\"dac-header\">")
             .append("        <img class=\"profile-avatar dac-avatar\" alt=\"").append(esc(a.getName())).append(" profile picture\" src=\"").append(profileAsset(a.getUsername(), a.getName())).append("\" />")
             .append("        <div>")
             .append("          <div class=\"dac-name\">").append(esc(a.getName())).append("</div>")
             .append("          <div class=\"dac-role\">").append(esc(a.getOccupation())).append("</div>")
             .append("        </div>")
             .append("      </div>")
             .append("      <div class=\"dac-company\">&#127970; ").append(esc(a.getCompany())).append("</div>")
             .append("      <div class=\"dac-meta\">")
             .append("        <span class=\"dac-tag\">").append(esc(a.getDepartment())).append("</span>")
             .append("        <span class=\"dac-tag\">Batch ").append(a.getGraduationYear()).append("</span>")
             .append("      </div>")
             .append("      <div style=\"font-size:12px; color:#64748b;\">&#9993; ").append(esc(a.getEmail())).append("</div>")
             .append("      <button type=\"button\" class=\"event-reg-btn\" style=\"width:100%; text-align:center; margin-top:8px;\" onclick=\"showToast('info', 'Connection request sent to ").append(escapeJs(a.getName())).append("!')\">Connect &rarr;</button>")
             .append("    </div>");
        }

        if (list.isEmpty()) {
            b.append("<p style=\"grid-column:1/-1; padding:30px; text-align:center; color:#94a3b8;\">No alumni match your search filter.</p>");
        }

        b.append("  </div>")
         .append("</div>");
        return b.toString();
    }

    // =========================================================================
    // Mentorship & Batchmates Hub
    // =========================================================================
    public static String mentorship(Alumni me, List<Alumni> batchmates, List<Alumni> all, String year) {
        TreeSet<Integer> years = new TreeSet<Integer>();
        for (Alumni a : all) years.add(a.getGraduationYear());

        StringBuilder b = new StringBuilder();

        // 1. Mentorship Header Banner
        b.append("<div class=\"dash-panel\" style=\"margin-bottom:24px; background:linear-gradient(135deg, #0b132b 0%, #1e1b4b 60%, #1e3a8a 100%); color:#fff; padding:30px 34px; border-radius:18px;\">")
         .append("  <div style=\"display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:16px;\">")
         .append("    <div>")
         .append("      <span style=\"background:rgba(245, 158, 11, 0.25); color:#fbbf24; font-size:11.5px; font-weight:700; padding:4px 12px; border-radius:9999px; text-transform:uppercase; letter-spacing:1px;\">Batch &amp; Mentorship Network</span>")
         .append("      <h2 style=\"font-size:26px; font-weight:800; margin:10px 0 6px 0; color:#fff;\">Mentorship &amp; Batchmates Hub</h2>")
         .append("      <p style=\"font-size:14px; color:#cbd5e1; max-width:640px; margin:0; line-height:1.5;\">");

        if (me != null) {
            b.append("Welcome, ").append(esc(me.getName())).append("! Connect with fellow batchmates from Class of ").append(me.getGraduationYear())
             .append(", explore peer connections, or schedule 1-on-1 mentorship sessions with verified alumni.");
        } else {
            b.append("Connect with alumni batchmates by graduation year and book 1-on-1 career guidance sessions with verified industry leaders.");
        }

        b.append("      </p>")
         .append("    </div>")
         .append("    <div style=\"display:flex; gap:10px; flex-wrap:wrap;\">")
         .append("      <a href=\"#batchmates-section\" class=\"btn-primary\" style=\"background:#3b82f6; text-decoration:none;\">Browse Batchmates &darr;</a>")
         .append("      <a href=\"#mentors-section\" class=\"btn-primary\" style=\"background:#f59e0b; color:#0f172a; text-decoration:none;\">Senior Mentors &darr;</a>")
         .append("      <button type=\"button\" class=\"btn-primary\" style=\"background:rgba(255,255,255,0.15); border:1px solid rgba(255,255,255,0.25);\" onclick=\"showToast('success', 'Mentorship application received! Our team will contact you.')\">Become a Mentor</button>")
         .append("    </div>")
         .append("  </div>")
         .append("</div>");

        // 2. Batch Year Selector Card
        b.append("<div class=\"standard-card\" id=\"batchmates-section\" style=\"margin-bottom:24px;\">")
         .append("  <div style=\"display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:14px; margin-bottom:16px;\">")
         .append("    <div>")
         .append("      <h3 style=\"font-size:18px; font-weight:800;\">Filter by Graduation Batch</h3>")
         .append("      <p style=\"font-size:13px; color:#64748b; margin-top:2px;\">Select a year to see batchmates from that graduating class.</p>")
         .append("    </div>")
         .append("    <form method=\"get\" action=\"/batchmates\" style=\"display:flex; gap:8px;\">")
         .append("      <input type=\"hidden\" name=\"year\" value=\"").append(esc(year != null ? year : "")).append("\">")
         .append("      <input class=\"filter-input\" name=\"q\" placeholder=\"Search in this batch...\" style=\"padding:8px 12px; font-size:13px; min-width:180px;\">")
         .append("      <button class=\"btn-primary\" style=\"padding:8px 14px; font-size:13px;\">Filter</button>")
         .append("    </form>")
         .append("  </div>");

        // Year Pills
        b.append("  <div class=\"chip-container\" style=\"margin-bottom:20px;\">")
         .append("    <a href=\"/batchmates\" class=\"chip-btn\" style=\"").append(year == null || year.isEmpty() ? "background:#2563eb; color:#fff; border-color:#2563eb;" : "").append("\">All Batches</a>");

        for (Integer y : years) {
            boolean isSelected = String.valueOf(y).equals(year);
            boolean isMyBatch = me != null && me.getGraduationYear() == y;
            b.append("    <a href=\"/batchmates?year=").append(y).append("\" class=\"chip-btn\" style=\"")
             .append(isSelected ? "background:#2563eb; color:#fff; border-color:#2563eb;" : "")
             .append("\">")
             .append("Class of ").append(y)
             .append(isMyBatch ? " &middot; &#9733; My Batch" : "")
             .append("</a>");
        }
        b.append("  </div>");

        // Batchmates Grid
        b.append("  <div style=\"display:flex; justify-content:space-between; align-items:center; margin-bottom:14px;\">")
         .append("    <div style=\"font-size:13.5px; font-weight:700; color:#475569;\">Showing ").append(batchmates.size())
         .append(year != null && !year.isEmpty() ? (" batchmates from Class of " + esc(year)) : " alumni across all batches").append("</div>")
         .append("  </div>")
         .append("  <div class=\"directory-grid\">");

        for (Alumni a : batchmates) {
            b.append("    <div class=\"directory-alumni-card\">")
             .append("      <div class=\"dac-header\">")
             .append("        <div class=\"dac-avatar\">").append(initials(a.getName())).append("</div>")
             .append("        <div>")
             .append("          <div class=\"dac-name\">").append(esc(a.getName())).append("</div>")
             .append("          <div class=\"dac-role\">").append(esc(a.getOccupation())).append("</div>")
             .append("        </div>")
             .append("      </div>")
             .append("      <div class=\"dac-company\">&#127970; ").append(esc(a.getCompany())).append("</div>")
             .append("      <div class=\"dac-meta\">")
             .append("        <span class=\"dac-tag\">").append(esc(a.getDepartment())).append("</span>")
             .append("        <span class=\"dac-tag\">Batch ").append(a.getGraduationYear()).append("</span>")
             .append("      </div>")
             .append("      <div style=\"font-size:12px; color:#64748b;\">&#9993; ").append(esc(a.getEmail())).append("</div>")
             .append("      <div style=\"display:flex; gap:8px; margin-top:10px;\">")
             .append("        <button type=\"button\" class=\"event-reg-btn\" style=\"flex:1; text-align:center; padding:7px 10px; font-size:12px;\" onclick=\"showToast('success', 'Connection request sent to ").append(escapeJs(a.getName())).append("!')\">Connect</button>")
             .append("        <button type=\"button\" class=\"event-reg-btn\" style=\"flex:1; text-align:center; padding:7px 10px; font-size:12px; background:#f59e0b;\" onclick=\"showToast('success', 'Mentorship request sent to ").append(escapeJs(a.getName())).append("!')\">Mentorship</button>")
             .append("      </div>")
             .append("    </div>");
        }

        if (batchmates.isEmpty()) {
            b.append("    <p style=\"grid-column:1/-1; padding:30px; text-align:center; color:#94a3b8;\">No alumni registered for this batch yet. Try selecting another batch above.</p>");
        }

        b.append("  </div>")
         .append("</div>");

        // 3. Featured Senior Mentors Section
        b.append("<div class=\"standard-card\" id=\"mentors-section\">")
         .append("  <div style=\"display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:12px; margin-bottom:18px;\">")
         .append("    <div>")
         .append("      <h3 style=\"font-size:18px; font-weight:800;\">&#127775; Featured Alumni Mentors Available for 1-on-1 Guidance</h3>")
         .append("      <p style=\"font-size:13px; color:#64748b; margin-top:2px;\">Book mock interviews, system design sessions, and career roadmap consultations.</p>")
         .append("    </div>")
         .append("    <span style=\"background:#ecfdf5; color:#059669; font-weight:700; font-size:12px; padding:5px 14px; border-radius:9999px; border:1px solid #a7f3d0;\">&#9679; 8 Active Mentors</span>")
         .append("  </div>")
         .append("  <div class=\"directory-grid\">")
         // Mentor 1
         .append("    <div class=\"directory-alumni-card\" style=\"border-top:4px solid #3b82f6;\">")
         .append("      <div class=\"dac-header\">")
         .append("        <div class=\"dac-avatar\">AR</div>")
         .append("        <div>")
         .append("          <div class=\"dac-name\">Ananya Rao <span class=\"verified-badge\">&#10003;</span></div>")
         .append("          <div class=\"dac-role\">Senior Software Engineer &middot; Google / Infosys</div>")
         .append("        </div>")
         .append("      </div>")
         .append("      <div style=\"font-size:12.5px; color:#334155; margin:6px 0;\"><strong>Expertise:</strong> Distributed Systems, Spring Boot, Big Tech Interviews</div>")
         .append("      <div style=\"font-size:12px; color:#f59e0b; font-weight:700;\">&#9733;&#9733;&#9733;&#9733;&#9733; 4.9 (28 sessions)</div>")
         .append("      <button type=\"button\" class=\"event-reg-btn\" style=\"width:100%; margin-top:10px; background:#2563eb;\" onclick=\"showToast('success', '1:1 Mentorship request booked with Ananya Rao! Google Meet link sent.')\">Book Mentorship Session &rarr;</button>")
         .append("    </div>")
         // Mentor 2
         .append("    <div class=\"directory-alumni-card\" style=\"border-top:4px solid #8b5cf6;\">")
         .append("      <div class=\"dac-header\">")
         .append("        <div class=\"dac-avatar\" style=\"background:linear-gradient(135deg, #8b5cf6, #6d28d9);\">RS</div>")
         .append("        <div>")
         .append("          <div class=\"dac-name\">Rohit Sharma <span class=\"verified-badge\">&#10003;</span></div>")
         .append("          <div class=\"dac-role\">Lead UX Designer &middot; Adobe</div>")
         .append("        </div>")
         .append("      </div>")
         .append("      <div style=\"font-size:12.5px; color:#334155; margin:6px 0;\"><strong>Expertise:</strong> Product Design, Portfolio Review, Design Systems</div>")
         .append("      <div style=\"font-size:12px; color:#f59e0b; font-weight:700;\">&#9733;&#9733;&#9733;&#9733;&#9733; 5.0 (19 sessions)</div>")
         .append("      <button type=\"button\" class=\"event-reg-btn\" style=\"width:100%; margin-top:10px; background:#7c3aed;\" onclick=\"showToast('success', '1:1 Mentorship request booked with Rohit Sharma! Confirmation sent.')\">Book Mentorship Session &rarr;</button>")
         .append("    </div>")
         // Mentor 3
         .append("    <div class=\"directory-alumni-card\" style=\"border-top:4px solid #10b981;\">")
         .append("      <div class=\"dac-header\">")
         .append("        <div class=\"dac-avatar\" style=\"background:linear-gradient(135deg, #10b981, #059669);\">SK</div>")
         .append("        <div>")
         .append("          <div class=\"dac-name\">Sneha Kulkarni <span class=\"verified-badge\">&#10003;</span></div>")
         .append("          <div class=\"dac-role\">Full Stack Dev &middot; Zerodha</div>")
         .append("        </div>")
         .append("      </div>")
         .append("      <div style=\"font-size:12.5px; color:#334155; margin:6px 0;\"><strong>Expertise:</strong> FinTech Architectures, React, Early-stage Startups</div>")
         .append("      <div style=\"font-size:12px; color:#f59e0b; font-weight:700;\">&#9733;&#9733;&#9733;&#9733;&#9733; 4.8 (15 sessions)</div>")
         .append("      <button type=\"button\" class=\"event-reg-btn\" style=\"width:100%; margin-top:10px; background:#059669;\" onclick=\"showToast('success', '1:1 Mentorship request booked with Sneha Kulkarni! Confirmation sent.')\">Book Mentorship Session &rarr;</button>")
         .append("    </div>")
         // Mentor 4
         .append("    <div class=\"directory-alumni-card\" style=\"border-top:4px solid #f59e0b;\">")
         .append("      <div class=\"dac-header\">")
         .append("        <div class=\"dac-avatar\" style=\"background:linear-gradient(135deg, #f59e0b, #d97706);\">RM</div>")
         .append("        <div>")
         .append("          <div class=\"dac-name\">Rahul Menon <span class=\"verified-badge\">&#10003;</span></div>")
         .append("          <div class=\"dac-role\">Cloud Architect &middot; AWS</div>")
         .append("        </div>")
         .append("      </div>")
         .append("      <div style=\"font-size:12.5px; color:#334155; margin:6px 0;\"><strong>Expertise:</strong> AWS / GCP DevOps, Kubernetes, Mock Technical Interviews</div>")
         .append("      <div style=\"font-size:12px; color:#f59e0b; font-weight:700;\">&#9733;&#9733;&#9733;&#9733;&#9733; 4.9 (34 sessions)</div>")
         .append("      <button type=\"button\" class=\"event-reg-btn\" style=\"width:100%; margin-top:10px; background:#d97706;\" onclick=\"showToast('success', '1:1 Mentorship request booked with Rahul Menon! Google Meet link sent.')\">Book Mentorship Session &rarr;</button>")
         .append("    </div>")
         .append("  </div>")
         .append("</div>");

        return b.toString();
    }

    // =========================================================================
    // Events & Announcements
    // =========================================================================
    public static String events(List<Event> list) {
        StringBuilder b = new StringBuilder();
        b.append("<div class=\"standard-card\">")
         .append("  <h2>Upcoming Campus &amp; Alumni Events</h2>")
         .append("  <p style=\"font-size:13.5px; color:#64748b; margin-bottom:20px;\">Participate in career webinars, reunions, and campus mentorship sessions.</p>")
         .append("  <div class=\"directory-grid\">");

        for (Event e : list) {
            String date = e.getDate() != null ? e.getDate() : "2026-12-20";
            String[] parts = date.split("-");
            String month = parts.length > 1 ? parts[1] : "12";
            String day = parts.length > 2 ? parts[2] : "20";

            b.append("    <div class=\"directory-alumni-card\">")
             .append("      <div style=\"display:flex; gap:14px; align-items:center;\">")
             .append("        <div class=\"event-date-box\"><span class=\"month\">").append(month).append("</span><span class=\"day\">").append(day).append("</span></div>")
             .append("        <div>")
             .append("          <h4 style=\"font-size:15px; font-weight:700;\">").append(esc(e.getTitle())).append("</h4>")
             .append("          <div style=\"font-size:12px; color:#64748b;\">&#128205; ").append(esc(e.getLocation())).append("</div>")
             .append("        </div>")
             .append("      </div>")
             .append("      <button type=\"button\" class=\"btn-primary\" style=\"margin-top:10px; justify-content:center;\" onclick=\"showToast('success', 'You have registered for: ").append(escapeJs(e.getTitle())).append("')\">RSVP / Register &rarr;</button>")
             .append("    </div>");
        }

        b.append("  </div>")
         .append("</div>");
        return b.toString();
    }

    // =========================================================================
    // Registration Form
    // =========================================================================
    public static String register() {
        return "<div class=\"form-box\">"
             + "  <h2>Register as Alumni</h2>"
             + "  <p class=\"form-desc\">Create your alumni profile to connect with fellow graduates and explore network opportunities.</p>"
             + "  <form method=\"post\" action=\"/register\">"
             + "    <div class=\"form-field\"><label>Username</label><input name=\"username\" type=\"text\" placeholder=\"e.g. rahul_m (min 3 chars)\" required></div>"
             + "    <div class=\"form-field\"><label>Full Name</label><input name=\"name\" type=\"text\" placeholder=\"e.g. Rahul Menon\" required></div>"
             + "    <div class=\"form-field\"><label>Email Address</label><input name=\"email\" type=\"email\" placeholder=\"e.g. rahul@example.com\" required></div>"
             + "    <div class=\"form-field\"><label>Password</label><input name=\"password\" type=\"password\" placeholder=\"8+ chars, 1 uppercase, 1 digit\" required></div>"
             + "    <div class=\"form-field\"><label>Graduation Year</label><input name=\"year\" type=\"number\" placeholder=\"e.g. 2020\" required></div>"
             + "    <div class=\"form-field\"><label>Department</label><select name=\"department\"><option>MCA</option><option>MBA</option><option>BCA</option><option>Computer Science</option></select></div>"
             + "    <div class=\"form-field\"><label>Current Occupation</label><input name=\"occupation\" type=\"text\" placeholder=\"e.g. Software Engineer\"></div>"
             + "    <div class=\"form-field\"><label>Company &amp; Location</label><input name=\"company\" type=\"text\" placeholder=\"e.g. Google, Bengaluru\"></div>"
             + "    <button class=\"btn-primary\" style=\"width:100%; justify-content:center; margin-top:8px;\">Submit Registration &rarr;</button>"
             + "  </form>"
             + "</div>";
    }

    // =========================================================================
    // Login Form (with Quick Fill Demo Chips)
    // =========================================================================
    public static String login() {
        return "<div class=\"form-box\">"
             + "  <h2>Log in to Alumni Connect</h2>"
             + "  <p class=\"form-desc\">Access the directory, view exclusive events, and message classmates.</p>"
             + "  <form method=\"post\" action=\"/login\">"
             + "    <div class=\"form-field\"><label>Username</label><input id=\"username\" name=\"username\" type=\"text\" required></div>"
             + "    <div class=\"form-field\"><label>Password</label><input id=\"password\" name=\"password\" type=\"password\" required></div>"
             + "    <button class=\"btn-primary\" style=\"width:100%; justify-content:center;\">Log in &rarr;</button>"
             + "    <div class=\"chip-group\">"
             + "      <span class=\"chip-label\">Quick Demo Credentials</span>"
             + "      <div class=\"chip-container\">"
             + "        <button type=\"button\" class=\"chip-btn\" onclick=\"fillCreds('ananya', 'Demo@1234', 'ananya@mail.com')\">"
             + "          <span>&#128100;</span> Fill Alumnus (ananya)"
             + "        </button>"
             + "        <button type=\"button\" class=\"chip-btn\" onclick=\"fillCreds('admin', 'Admin@123', 'admin@college.edu')\">"
             + "          <span>&#128273;</span> Fill Admin (admin)"
             + "        </button>"
             + "      </div>"
             + "    </div>"
             + "    <script>"
             + "    function fillCreds(u, p, email) {"
             + "      document.getElementById('username').value = u;"
             + "      document.getElementById('password').value = p;"
             + "      showToast('info', 'Credentials filled for ' + email);"
             + "    }"
             + "    </script>"
             + "  </form>"
             + "</div>";
    }

    // =========================================================================
    // Profile View & Edit
    // =========================================================================
    public static String profile(Alumni a) {
        StringBuilder b = new StringBuilder();
        b.append("<div class=\"standard-card\" style=\"max-width:700px; margin:0 auto;\">")
         .append("  <h2>My Alumni Profile</h2>")
         .append("  <div style=\"display:flex; align-items:center; gap:18px; margin:20px 0; padding-bottom:20px; border-bottom:1px solid #e2e8f0;\">")
         .append("    <img class=\"profile-avatar dac-avatar\" alt=\"").append(esc(a.getName())).append(" profile picture\" src=\"").append(profileAsset(a.getUsername(), a.getName())).append("\" style=\"width:64px; height:64px;\" />")
         .append("    <div>")
         .append("      <h3 style=\"font-size:18px; font-weight:800;\">").append(esc(a.getName())).append("</h3>")
         .append("      <div style=\"font-size:13px; color:#2563eb; font-weight:600;\">@").append(esc(a.getUsername())).append(" &middot; ").append(esc(a.getDepartment())).append(" (Batch ").append(a.getGraduationYear()).append(")</div>")
         .append("      <div style=\"font-size:12px; color:#64748b;\">&#9993; ").append(esc(a.getEmail())).append("</div>")
         .append("    </div>")
         .append("  </div>")
         .append("  <form method=\"post\" action=\"/profile\">")
         .append("    <h4 style=\"font-size:15px; margin-bottom:14px;\">Update Professional Details</h4>")
         .append("    <div class=\"form-field\"><label>Current Role / Designation</label><input name=\"occupation\" type=\"text\" value=\"").append(esc(a.getOccupation())).append("\"></div>")
         .append("    <div class=\"form-field\"><label>Company &amp; Location</label><input name=\"company\" type=\"text\" value=\"").append(esc(a.getCompany())).append("\"></div>")
         .append("    <button class=\"btn-primary\">Save Changes &rarr;</button>")
         .append("  </form>")
         .append("</div>");
        return b.toString();
    }

    // =========================================================================
    // Admin Portal
    // =========================================================================
    public static String admin(List<Alumni> pending, List<Alumni> all) {
        StringBuilder b = new StringBuilder();
        b.append("<div class=\"standard-card\">")
         .append("  <h2>Administrator Portal</h2>")
         .append("  <p style=\"font-size:13.5px; color:#64748b; margin-bottom:20px;\">Review registrations, manage alumni records, post official announcements and schedule events.</p>")
         .append("  <div class=\"dash-panel\" style=\"margin-bottom:24px;\">")
         .append("    <div class=\"dash-panel-header\">")
         .append("      <h3><span>&#9888;</span> Pending Registrations Awaiting Verification (").append(pending.size()).append(")</h3>")
         .append("    </div>")
         .append("    <div class=\"data-table-wrap\">")
         .append("      <table class=\"modern-table\">")
         .append("        <thead><tr><th>Applicant Name</th><th>Email</th><th>Batch</th><th>Role</th><th>Actions</th></tr></thead>")
         .append("        <tbody>");

        for (Alumni a : pending) {
            b.append("        <tr>")
             .append("          <td><b>").append(esc(a.getName())).append("</b> (@").append(esc(a.getUsername())).append(")</td>")
             .append("          <td>").append(esc(a.getEmail())).append("</td>")
             .append("          <td>").append(esc(a.getDepartment())).append(" ").append(a.getGraduationYear()).append("</td>")
             .append("          <td>").append(esc(a.getOccupation())).append(" @ ").append(esc(a.getCompany())).append("</td>")
             .append("          <td>")
             .append("            <form class=\"inline\" method=\"post\" action=\"/admin/verify\" style=\"display:inline;\">")
             .append("              <input type=\"hidden\" name=\"username\" value=\"").append(esc(a.getUsername())).append("\">")
             .append("              <button class=\"btn-primary\" style=\"padding:4px 12px; font-size:12px; background:#16a34a;\">&#10003; Approve</button>")
             .append("            </form> ")
             .append("            <form class=\"inline\" method=\"post\" action=\"/admin/delete\" style=\"display:inline;\">")
             .append("              <input type=\"hidden\" name=\"username\" value=\"").append(esc(a.getUsername())).append("\">")
             .append("              <button class=\"btn-primary\" style=\"padding:4px 12px; font-size:12px; background:#dc2626;\">&#10005; Reject</button>")
             .append("            </form>")
             .append("          </td>")
             .append("        </tr>");
        }

        if (pending.isEmpty()) {
            b.append("        <tr><td colspan=\"5\" style=\"text-align:center; padding:20px; color:#16a34a; font-weight:600;\">&#10003; All alumni accounts are currently verified!</td></tr>");
        }

        b.append("        </tbody></table></div></div>");

        // Action Forms
        b.append("  <div class=\"middle-grid\" style=\"grid-template-columns:1fr 1fr;\">")
         .append("    <form class=\"dash-panel\" method=\"post\" action=\"/admin/announce\">")
         .append("      <h3><span>&#128227;</span> Post College Announcement</h3>")
         .append("      <div class=\"form-field\" style=\"margin-top:12px;\"><label>Announcement Title</label><input name=\"title\" required placeholder=\"e.g. Mentorship Drive 2026\"></div>")
         .append("      <div class=\"form-field\"><label>Message Content</label><textarea name=\"body\" rows=\"3\" required placeholder=\"Enter announcement text...\"></textarea></div>")
         .append("      <button class=\"btn-primary\">Publish Announcement &rarr;</button>")
         .append("    </form>")
         .append("    <form class=\"dash-panel\" method=\"post\" action=\"/admin/event\">")
         .append("      <h3><span>&#128197;</span> Schedule Alumni Event</h3>")
         .append("      <div class=\"form-field\" style=\"margin-top:12px;\"><label>Event Title</label><input name=\"title\" required placeholder=\"e.g. Annual Alumni Meet\"></div>")
         .append("      <div class=\"form-field\"><label>Event Date</label><input name=\"date\" type=\"date\" required></div>")
         .append("      <div class=\"form-field\"><label>Location / Mode</label><input name=\"location\" required placeholder=\"e.g. Campus Auditorium / Online\"></div>")
         .append("      <button class=\"btn-primary\">Schedule Event &rarr;</button>")
         .append("    </form>")
         .append("  </div>")
         .append("</div>");

        return b.toString();
    }
}
