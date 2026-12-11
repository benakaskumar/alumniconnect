package servlet;

import model.Alumni;
import web.Page;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

/**
 * HomeServlet: Landing page displaying hero introduction, college statistics,
 * recent announcements, and recently verified alumni.
 * URL Patterns: /, /home, /index.html
 */
@WebServlet(name = "HomeServlet", urlPatterns = {"/", "/home", "/index.html"})
public class HomeServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html; charset=UTF-8");
        Alumni loggedIn = getLoggedInUser(request);

        Map<String, String> queryParams = new HashMap<String, String>();
        if (request.getParameter("msg") != null) queryParams.put("msg", request.getParameter("msg"));
        if (request.getParameter("err") != null) queryParams.put("err", request.getParameter("err"));

        int eventCount = getService().events().size();
        String homeBody = Page.home(loggedIn, getService().announcements(), getService().search("", ""), eventCount);

        PrintWriter out = response.getWriter();
        out.println(Page.layout("Home", loggedIn, homeBody, queryParams));
    }
}

