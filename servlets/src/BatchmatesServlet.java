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
import java.util.List;
import java.util.Map;

/**
 * BatchmatesServlet: Dedicated endpoint for batchmates discovery and mentorship network.
 * URL Mapping: /batchmates, /mentorship
 */
@WebServlet(name = "BatchmatesServlet", urlPatterns = {"/batchmates", "/mentorship"})
public class BatchmatesServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html; charset=UTF-8");
        Alumni loggedIn = getLoggedInUser(request);

        String yearParam = request.getParameter("year");
        if (yearParam == null && loggedIn != null && loggedIn.getGraduationYear() > 0) {
            yearParam = String.valueOf(loggedIn.getGraduationYear());
        }

        String query = request.getParameter("q");
        List<Alumni> batchmates = getService().search(query != null ? query : "", yearParam != null ? yearParam : "");
        List<Alumni> allVerified = getService().search("", "");

        Map<String, String> queryParams = new HashMap<String, String>();
        if (request.getParameter("msg") != null) queryParams.put("msg", request.getParameter("msg"));
        if (request.getParameter("err") != null) queryParams.put("err", request.getParameter("err"));

        PrintWriter out = response.getWriter();
        out.println(Page.layout("Mentorship & Batch", loggedIn, Page.mentorship(loggedIn, batchmates, allVerified, yearParam), queryParams));
    }
}

