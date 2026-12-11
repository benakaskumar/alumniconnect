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
 * DirectoryServlet: Searchable alumni directory with keyword and batch year filtering.
 * URL Mapping: /directory
 */
@WebServlet(name = "DirectoryServlet", urlPatterns = {"/directory"})
public class DirectoryServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html; charset=UTF-8");
        Alumni loggedIn = getLoggedInUser(request);

        String keyword = request.getParameter("q");
        String year = request.getParameter("year");

        List<Alumni> matched = getService().search(keyword, year);
        List<Alumni> allVerified = getService().search("", "");

        Map<String, String> queryParams = new HashMap<String, String>();
        if (request.getParameter("msg") != null) queryParams.put("msg", request.getParameter("msg"));
        if (request.getParameter("err") != null) queryParams.put("err", request.getParameter("err"));

        PrintWriter out = response.getWriter();
        out.println(Page.layout("Directory", loggedIn, Page.directory(matched, allVerified, keyword, year), queryParams));
    }
}

