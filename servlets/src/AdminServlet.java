package servlet;

import model.Alumni;
import web.Page;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

/**
 * AdminServlet: Administrator dashboard to approve registrations,
 * manage alumni profiles, broadcast announcements, and schedule events.
 * URL Mappings: /admin, /admin/verify, /admin/delete, /admin/event, /admin/announcement
 */
@WebServlet(name = "AdminServlet", urlPatterns = {
        "/admin", "/admin/verify", "/admin/delete", "/admin/event", "/admin/announcement"
})
public class AdminServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html; charset=UTF-8");
        Alumni loggedIn = getLoggedInUser(request);

        if (loggedIn == null || !loggedIn.isAdmin()) {
            response.sendRedirect(request.getContextPath() + "/login?err=" +
                    URLEncoder.encode("Administrator privileges required.", "UTF-8"));
            return;
        }

        Map<String, String> queryParams = new HashMap<String, String>();
        if (request.getParameter("msg") != null) queryParams.put("msg", request.getParameter("msg"));
        if (request.getParameter("err") != null) queryParams.put("err", request.getParameter("err"));

        PrintWriter out = response.getWriter();
        out.println(Page.layout("Admin", loggedIn, Page.admin(getService().pending(), getService().everyone()), queryParams));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Alumni loggedIn = getLoggedInUser(request);
        if (loggedIn == null || !loggedIn.isAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied");
            return;
        }

        String path = request.getRequestURI();
        String action = request.getParameter("action");
        if (action == null) {
            if (path.endsWith("/verify")) action = "verify";
            else if (path.endsWith("/delete")) action = "delete";
            else if (path.endsWith("/event")) action = "event";
            else if (path.endsWith("/announcement") || path.endsWith("/announce")) action = "announcement";
        }

        if ("verify".equalsIgnoreCase(action)) {
            String u = request.getParameter("username");
            if (u != null) {
                getService().verify(u);
                response.sendRedirect(request.getContextPath() + "/admin?msg=" +
                        URLEncoder.encode("Verified registration for @" + u, "UTF-8"));
                return;
            }
        } else if ("delete".equalsIgnoreCase(action)) {
            String u = request.getParameter("username");
            if (u != null) {
                getService().delete(u);
                response.sendRedirect(request.getContextPath() + "/admin?msg=" +
                        URLEncoder.encode("Deleted record for @" + u, "UTF-8"));
                return;
            }
        } else if ("event".equalsIgnoreCase(action)) {
            String title = request.getParameter("title");
            String date = request.getParameter("date");
            String location = request.getParameter("location");
            if (title != null && !title.trim().isEmpty()) {
                getService().addEvent(title, date, location);
                response.sendRedirect(request.getContextPath() + "/admin?msg=" +
                        URLEncoder.encode("Event added: " + title, "UTF-8"));
                return;
            }
        } else if ("announcement".equalsIgnoreCase(action)) {
            String title = request.getParameter("title");
            String body = request.getParameter("body");
            if (title != null && !title.trim().isEmpty()) {
                getService().addAnnouncement(title, body);
                response.sendRedirect(request.getContextPath() + "/admin?msg=" +
                        URLEncoder.encode("Announcement published.", "UTF-8"));
                return;
            }
        }

        response.sendRedirect(request.getContextPath() + "/admin");
    }
}

