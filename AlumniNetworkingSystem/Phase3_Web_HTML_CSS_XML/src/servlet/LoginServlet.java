package servlet;

import exception.InvalidAlumniException;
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
 * LoginServlet: Handles user authentication for alumni and administrators.
 * URL Mapping: /login
 */
@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html; charset=UTF-8");
        Alumni loggedIn = getLoggedInUser(request);

        Map<String, String> queryParams = new HashMap<String, String>();
        if (request.getParameter("msg") != null) queryParams.put("msg", request.getParameter("msg"));
        if (request.getParameter("err") != null) queryParams.put("err", request.getParameter("err"));

        PrintWriter out = response.getWriter();
        out.println(Page.layout("Log in", loggedIn, Page.login(), queryParams));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        try {
            Alumni user = getService().login(username, password);

            // Establish authenticated session
            HttpSession session = request.getSession(true);
            session.setAttribute("user", user);
            session.setAttribute("username", user.getUsername());
            session.setAttribute("isAdmin", user.isAdmin());

            if (user.isAdmin()) {
                response.sendRedirect(request.getContextPath() + "/admin?msg=" +
                        URLEncoder.encode("Welcome back, " + user.getName() + "!", "UTF-8"));
            } else {
                response.sendRedirect(request.getContextPath() + "/directory?msg=" +
                        URLEncoder.encode("Welcome back, " + user.getName() + "!", "UTF-8"));
            }
        } catch (InvalidAlumniException e) {
            response.sendRedirect(request.getContextPath() + "/login?err=" +
                    URLEncoder.encode(e.getMessage(), "UTF-8"));
        }
    }
}

