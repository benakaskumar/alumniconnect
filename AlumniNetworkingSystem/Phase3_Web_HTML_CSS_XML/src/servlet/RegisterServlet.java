package servlet;

import exception.InvalidAlumniException;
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
 * RegisterServlet: Handles alumni registration with input validation.
 * URL Mapping: /register
 */
@WebServlet(name = "RegisterServlet", urlPatterns = {"/register"})
public class RegisterServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html; charset=UTF-8");
        Alumni loggedIn = getLoggedInUser(request);

        Map<String, String> queryParams = new HashMap<String, String>();
        if (request.getParameter("msg") != null) queryParams.put("msg", request.getParameter("msg"));
        if (request.getParameter("err") != null) queryParams.put("err", request.getParameter("err"));

        PrintWriter out = response.getWriter();
        out.println(Page.layout("Register", loggedIn, Page.register(), queryParams));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String name = request.getParameter("name");
        String password = request.getParameter("password");
        String email = request.getParameter("email");
        String year = request.getParameter("year");
        String department = request.getParameter("department");
        String occupation = request.getParameter("occupation");
        String company = request.getParameter("company");

        try {
            getService().register(username, name, password, email, year, department, occupation, company);
            response.sendRedirect(request.getContextPath() + "/login?msg=" +
                    URLEncoder.encode("Registration successful! An administrator will verify your account before you can log in.", "UTF-8"));
        } catch (InvalidAlumniException e) {
            response.sendRedirect(request.getContextPath() + "/register?err=" +
                    URLEncoder.encode(e.getMessage(), "UTF-8"));
        }
    }
}

