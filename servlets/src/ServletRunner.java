package servlet;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.awt.Desktop;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ServletRunner: Standalone Embedded Servlet Container.
 * Executes standard javax.servlet.http.HttpServlet classes without requiring external Apache Tomcat.
 * Runs on http://localhost:8080 (or next open port).
 */
public class ServletRunner {

    private static final Map<String, HttpServlet> servletMap = new LinkedHashMap<String, HttpServlet>();
    private static final Map<String, SimpleSession> sessionStore = new ConcurrentHashMap<String, SimpleSession>();
    private static final Map<String, Object> contextAttributes = new ConcurrentHashMap<String, Object>();
    private static File webDir;

    public static void main(String[] args) throws Exception {
        int targetPort = 8080;
        if (args.length > 0) {
            try { targetPort = Integer.parseInt(args[0]); } catch (Exception ignored) {}
        }

        webDir = locateWebDir();

        System.out.println("=============================================================");
        System.out.println("      ALUMNI NETWORKING SYSTEM - EMBEDDED SERVLET RUNNER");
        System.out.println("=============================================================");
        System.out.println("Initializing Servlets...");

        // Instantiate all Servlets
        HttpServlet homeServlet = new HomeServlet();
        HttpServlet loginServlet = new LoginServlet();
        HttpServlet registerServlet = new RegisterServlet();
        HttpServlet directoryServlet = new DirectoryServlet();
        HttpServlet batchmatesServlet = new BatchmatesServlet();
        HttpServlet profileServlet = new ProfileServlet();
        HttpServlet adminServlet = new AdminServlet();
        HttpServlet eventServlet = new EventServlet();
        HttpServlet logoutServlet = new LogoutServlet();

        // Initialize Servlets with Mock Config
        ServletContext context = createServletContext();
        initServlet(homeServlet, "HomeServlet", context);
        initServlet(loginServlet, "LoginServlet", context);
        initServlet(registerServlet, "RegisterServlet", context);
        initServlet(directoryServlet, "DirectoryServlet", context);
        initServlet(batchmatesServlet, "BatchmatesServlet", context);
        initServlet(profileServlet, "ProfileServlet", context);
        initServlet(adminServlet, "AdminServlet", context);
        initServlet(eventServlet, "EventServlet", context);
        initServlet(logoutServlet, "LogoutServlet", context);

        // Register Mappings (matching web.xml)
        servletMap.put("/login", loginServlet);
        servletMap.put("/register", registerServlet);
        servletMap.put("/directory", directoryServlet);
        servletMap.put("/batchmates", batchmatesServlet);
        servletMap.put("/mentorship", batchmatesServlet);
        servletMap.put("/profile", profileServlet);
        servletMap.put("/admin", adminServlet);
        servletMap.put("/events", eventServlet);
        servletMap.put("/logout", logoutServlet);
        servletMap.put("/home", homeServlet);
        servletMap.put("/", homeServlet);

        // Bind to targetPort, or probe next available port if port is busy
        HttpServer server = null;
        int activePort = targetPort;
        for (int p = targetPort; p < targetPort + 20; p++) {
            try {
                server = HttpServer.create(new InetSocketAddress(p), 0);
                activePort = p;
                break;
            } catch (IOException e) {
                // Try next port
            }
        }

        if (server == null) {
            System.err.println("Error: Could not bind HTTP server on ports " + targetPort + " to " + (targetPort + 19));
            return;
        }

        server.createContext("/", new ServletDispatcherHandler());
        server.setExecutor(null);
        server.start();

        String url = "http://localhost:" + activePort;
        System.out.println("-------------------------------------------------------------");
        System.out.println(">>> Servlet Web Engine started successfully!");
        System.out.println(">>> Open URL in browser: " + url);
        System.out.println(">>> Press Ctrl+C in this console to stop the server.");
        System.out.println("=============================================================");

        // Automatically open default browser
        openBrowser(url);
    }

    private static void openBrowser(String url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
            } else {
                new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", url).start();
            }
        } catch (Throwable ignored) {}
    }

    private static void initServlet(HttpServlet servlet, String name, ServletContext ctx) {
        try {
            servlet.init(new ServletConfig() {
                public String getServletName() { return name; }
                public ServletContext getServletContext() { return ctx; }
                public String getInitParameter(String n) { return null; }
            });
            System.out.println("  [Registered] " + name);
        } catch (ServletException e) {
            System.err.println("Failed to init " + name + ": " + e.getMessage());
        }
    }

    private static ServletContext createServletContext() {
        return new ServletContext() {
            public String getContextPath() { return ""; }
            public Object getAttribute(String name) { return contextAttributes.get(name); }
            public void setAttribute(String name, Object object) { contextAttributes.put(name, object); }
            public void removeAttribute(String name) { contextAttributes.remove(name); }
        };
    }

    private static File locateWebDir() {
        File[] candidates = {
                new File("web"),
                new File("servlets/web"),
                new File("AlumniNetworkingSystem/Phase3_Web_HTML_CSS_XML/web"),
                new File("../web"),
                new File("../../servlets/web")
        };
        for (File f : candidates) {
            if (f.exists() && f.isDirectory()) return f;
        }
        return new File("web");
    }

    private static class ServletDispatcherHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();

            // Serve Static CSS and asset Files
            if (path.startsWith("/css/")) {
                serveStaticFile(exchange, path);
                return;
            }

            // Find matching servlet
            HttpServlet servlet = null;
            if ("/".equals(path) || "/home".equals(path)) {
                servlet = servletMap.get("/");
            } else {
                for (Map.Entry<String, HttpServlet> entry : servletMap.entrySet()) {
                    String pattern = entry.getKey();
                    if ("/".equals(pattern)) continue;
                    if (path.equals(pattern) || path.startsWith(pattern + "/")) {
                        servlet = entry.getValue();
                        break;
                    }
                }
            }

            if (servlet == null) {
                servlet = servletMap.get("/");
            }

            // Process request through Servlet API
            HttpServletRequestAdapter req = new HttpServletRequestAdapter(exchange);
            HttpServletResponseAdapter resp = new HttpServletResponseAdapter(exchange);

            try {
                System.out.printf("[%s] %s -> Executing %s%n",
                        req.getMethod(), path, servlet.getClass().getSimpleName());
                servlet.service(req, resp);
                resp.commit();
            } catch (Exception ex) {
                System.err.println("Servlet Execution Error: " + ex.getMessage());
                ex.printStackTrace();
                sendErrorResponse(exchange, 500, "Internal Servlet Error: " + ex.getMessage());
            }
        }

        private void serveStaticFile(HttpExchange ex, String path) throws IOException {
            File file = new File(webDir, path.replaceFirst("^/", ""));
            if (!file.exists() || file.isDirectory()) {
                sendErrorResponse(ex, 404, "Static file not found: " + path);
                return;
            }
            byte[] bytes = Files.readAllBytes(file.toPath());
            ex.getResponseHeaders().set("Content-Type", "text/css; charset=UTF-8");
            ex.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = ex.getResponseBody()) {
                os.write(bytes);
            }
        }

        private void sendErrorResponse(HttpExchange ex, int code, String msg) throws IOException {
            byte[] b = ("<html><body><h2>" + msg + "</h2></body></html>").getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            ex.sendResponseHeaders(code, b.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(b); }
        }
    }

    // =========================================================================
    // HttpServletRequest Adapter
    // =========================================================================
    private static class HttpServletRequestAdapter implements HttpServletRequest {
        private final HttpExchange exchange;
        private final Map<String, String[]> parameters = new HashMap<String, String[]>();
        private final Map<String, Object> attributes = new HashMap<String, Object>();
        private String sessionId = null;

        public HttpServletRequestAdapter(HttpExchange exchange) {
            this.exchange = exchange;
            parseParameters();
            extractSessionId();
        }

        private void parseParameters() {
            // Parse Query String
            String rawQuery = exchange.getRequestURI().getRawQuery();
            parseQueryString(rawQuery);

            // Parse Form POST body if URL encoded
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                try {
                    InputStream is = exchange.getRequestBody();
                    ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                    byte[] data = new byte[1024];
                    int n;
                    while ((n = is.read(data, 0, data.length)) != -1) {
                        buffer.write(data, 0, n);
                    }
                    String body = new String(buffer.toByteArray(), StandardCharsets.UTF_8);
                    parseQueryString(body);
                } catch (IOException ignored) {}
            }
        }

        private void parseQueryString(String query) {
            if (query == null || query.trim().isEmpty()) return;
            for (String pair : query.split("&")) {
                int idx = pair.indexOf("=");
                try {
                    String key = idx > 0 ? URLDecoder.decode(pair.substring(0, idx), "UTF-8") : pair;
                    String val = (idx > 0 && pair.length() > idx + 1) ? URLDecoder.decode(pair.substring(idx + 1), "UTF-8") : "";
                    String[] existing = parameters.get(key);
                    if (existing == null) {
                        parameters.put(key, new String[]{val});
                    } else {
                        String[] updated = Arrays.copyOf(existing, existing.length + 1);
                        updated[existing.length] = val;
                        parameters.put(key, updated);
                    }
                } catch (UnsupportedEncodingException ignored) {}
            }
        }

        private void extractSessionId() {
            List<String> cookieHeaders = exchange.getRequestHeaders().get("Cookie");
            if (cookieHeaders != null) {
                for (String header : cookieHeaders) {
                    for (String c : header.split(";")) {
                        String[] parts = c.trim().split("=");
                        if (parts.length == 2 && "JSESSIONID".equalsIgnoreCase(parts[0])) {
                            this.sessionId = parts[1];
                        }
                    }
                }
            }
        }

        public String getParameter(String name) {
            String[] vals = parameters.get(name);
            return (vals != null && vals.length > 0) ? vals[0] : null;
        }

        public Map<String, String[]> getParameterMap() { return parameters; }
        public String getMethod() { return exchange.getRequestMethod(); }
        public String getRequestURI() { return exchange.getRequestURI().getPath(); }
        public String getContextPath() { return ""; }

        public HttpSession getSession() { return getSession(true); }

        public HttpSession getSession(boolean create) {
            if (sessionId != null && sessionStore.containsKey(sessionId)) {
                return sessionStore.get(sessionId);
            }
            if (create) {
                String newId = UUID.randomUUID().toString();
                SimpleSession session = new SimpleSession(newId);
                sessionStore.put(newId, session);
                this.sessionId = newId;
                exchange.getResponseHeaders().add("Set-Cookie", "JSESSIONID=" + newId + "; Path=/; HttpOnly");
                return session;
            }
            return null;
        }

        public Object getAttribute(String name) { return attributes.get(name); }
        public void setAttribute(String name, Object o) { attributes.put(name, o); }
        public void removeAttribute(String name) { attributes.remove(name); }

        public RequestDispatcher getRequestDispatcher(String path) { return null; }
        public BufferedReader getReader() { return new BufferedReader(new InputStreamReader(exchange.getRequestBody())); }
        public Cookie[] getCookies() { return new Cookie[0]; }
    }

    // =========================================================================
    // HttpServletResponse Adapter
    // =========================================================================
    private static class HttpServletResponseAdapter implements HttpServletResponse {
        private final HttpExchange exchange;
        private final ByteArrayOutputStream outputBuffer = new ByteArrayOutputStream();
        private PrintWriter writer;
        private int status = 200;
        private boolean committed = false;

        public HttpServletResponseAdapter(HttpExchange exchange) {
            this.exchange = exchange;
        }

        public void setContentType(String type) {
            exchange.getResponseHeaders().set("Content-Type", type);
        }

        public void setCharacterEncoding(String charset) {}

        public PrintWriter getWriter() {
            if (writer == null) {
                writer = new PrintWriter(new OutputStreamWriter(outputBuffer, StandardCharsets.UTF_8), true);
            }
            return writer;
        }

        public void setStatus(int sc) {
            this.status = sc;
        }

        public void sendRedirect(String location) throws IOException {
            exchange.getResponseHeaders().set("Location", location);
            this.status = 302;
            commit();
        }

        public void sendError(int sc, String msg) throws IOException {
            this.status = sc;
            setContentType("text/html; charset=UTF-8");
            getWriter().println("<html><body><h1>Error " + sc + ": " + msg + "</h1></body></html>");
            commit();
        }

        public void addCookie(Cookie cookie) {
            exchange.getResponseHeaders().add("Set-Cookie", cookie.getName() + "=" + cookie.getValue() + "; Path=" + cookie.getPath());
        }

        public void commit() throws IOException {
            if (committed) return;
            committed = true;
            if (writer != null) {
                writer.flush();
            }
            byte[] responseBytes = outputBuffer.toByteArray();
            exchange.sendResponseHeaders(status, status == 302 ? -1 : responseBytes.length);
            if (status != 302 && responseBytes.length > 0) {
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(responseBytes);
                }
            } else {
                exchange.getResponseBody().close();
            }
        }
    }

    // =========================================================================
    // Simple HttpSession Implementation
    // =========================================================================
    private static class SimpleSession implements HttpSession {
        private final String id;
        private final Map<String, Object> attributes = new ConcurrentHashMap<String, Object>();

        public SimpleSession(String id) { this.id = id; }
        public String getId() { return id; }
        public Object getAttribute(String name) { return attributes.get(name); }
        public void setAttribute(String name, Object value) { attributes.put(name, value); }
        public void removeAttribute(String name) { attributes.remove(name); }
        public void invalidate() {
            attributes.clear();
            sessionStore.remove(id);
        }
        public boolean isNew() { return false; }
    }
}
