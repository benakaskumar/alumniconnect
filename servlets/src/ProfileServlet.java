package servlet;

import model.Alumni;
import web.Page;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

/**
 * ProfileServlet: View and edit personal alumni details (occupation, company).
 * URL Pattern: /profile
 */
@WebServlet(name = "ProfileServlet", urlPatterns = {"/profile"})
public class ProfileServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html; charset=UTF-8");
        Alumni loggedIn = getLoggedInUser(request);

        if (loggedIn == null) {
            response.sendRedirect(request.getContextPath() + "/login?err=" +
                    URLEncoder.encode("Please log in first.", "UTF-8"));
            return;
        }

        // Fetch fresh object from service
        Alumni fresh = getService().find(loggedIn.getUsername());
        if (fresh == null) fresh = loggedIn;

        Map<String, String> queryParams = new HashMap<String, String>();
        if (request.getParameter("msg") != null) queryParams.put("msg", request.getParameter("msg"));
        if (request.getParameter("err") != null) queryParams.put("err", request.getParameter("err"));

        PrintWriter out = response.getWriter();
        out.println(Page.layout("Profile", fresh, Page.profile(fresh), queryParams));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Alumni loggedIn = getLoggedInUser(request);
        if (loggedIn == null) {
            response.sendRedirect(request.getContextPath() + "/login?err=" +
                    URLEncoder.encode("Please log in first.", "UTF-8"));
            return;
        }

        String occupation = request.getParameter("occupation");
        String company = request.getParameter("company");

        getService().updateProfile(loggedIn.getUsername(), occupation, company);

        // Update cached session user
        Alumni updated = getService().find(loggedIn.getUsername());
        HttpSession session = request.getSession(false);
        if (session != null && updated != null) {
            session.setAttribute("user", updated);
        }

        response.sendRedirect(request.getContextPath() + "/profile?msg=" +
                URLEncoder.encode("Profile saved.", "UTF-8"));
    }
}

