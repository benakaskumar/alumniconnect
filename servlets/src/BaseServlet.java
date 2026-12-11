package servlet;

import model.Alumni;
import service.AlumniOperations;
import storage.XmlStore;
import service.AlumniService;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.io.File;

/**
 * BaseServlet: Shared foundational class providing service access
 * and session state management for all system servlets.
 */
public abstract class BaseServlet extends HttpServlet {

    protected AlumniOperations getService() {
        ServletContext ctx = getServletContext();
        if (ctx == null) {
            return getFallbackService();
        }
        synchronized (ctx) {
            AlumniOperations service = (AlumniOperations) ctx.getAttribute("alumniService");
            if (service == null) {
                service = getFallbackService();
                ctx.setAttribute("alumniService", service);
            }
            return service;
        }
    }

    private static AlumniOperations fallbackService = null;
    private static synchronized AlumniOperations getFallbackService() {
        if (fallbackService == null) {
            File dataXml = locateDataFile("data/alumni.xml");
            File dataXsd = locateDataFile("data/alumni.xsd");
            XmlStore store = new XmlStore(dataXml, dataXsd);
            fallbackService = new AlumniService(store);
        }
        return fallbackService;
    }

    private static File locateDataFile(String relPath) {
        File f = new File(relPath);
        if (f.exists()) return f;
        File inP3 = new File("AlumniNetworkingSystem/Phase3_Web_HTML_CSS_XML/" + relPath);
        if (inP3.exists()) return inP3;
        File up = new File("../" + relPath);
        if (up.exists()) return up;
        return f;
    }

    protected Alumni getLoggedInUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;
        Object obj = session.getAttribute("user");
        if (obj instanceof Alumni) {
            return (Alumni) obj;
        }
        return null;
    }
}

