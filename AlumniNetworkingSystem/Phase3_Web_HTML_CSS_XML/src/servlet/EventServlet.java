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
 * EventServlet: Displays campus announcements and alumni events.
 * URL Mapping: /events
 */
@WebServlet(name = "EventServlet", urlPatterns = {"/events"})
public class EventServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html; charset=UTF-8");
        Alumni loggedIn = getLoggedInUser(request);

        Map<String, String> queryParams = new HashMap<String, String>();
        if (request.getParameter("msg") != null) queryParams.put("msg", request.getParameter("msg"));
        if (request.getParameter("err") != null) queryParams.put("err", request.getParameter("err"));

        PrintWriter out = response.getWriter();
        out.println(Page.layout("Events", loggedIn, Page.events(getService().events()), queryParams));
    }
}

