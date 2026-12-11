PHASE 3 - HTML, CSS3 and XML (Java backend)
===========================================
Builds on Phase 2 (same packages: model, service, exception, app) and adds:
  storage/XmlStore.java   XML data store (Java DOM API), validated against data/alumni.xsd
  web/Page.java           generates the HTML5 pages
  web/WebServer.java      JDK built-in HTTP server (no external libraries)
  web/css/style.css       CSS3 stylesheet (variables, flexbox, grid, gradients, transitions, media queries)
  data/alumni.xml         XML database (alumni, events, announcements)   data/alumni.xsd  its XML Schema

RUN (needs a JDK, Java 8 or newer)
  Windows: double-click run.bat      Mac/Linux: ./run.sh
  Then open http://localhost:8080   (run.bat opens it automatically)
  Tests:   test.bat  or  ./run.sh test
  VS Code: open THIS folder, open src/app/Main.java, click Run above main.
           The app must start from this folder so it can find data/ and web/.

LOGINS   Alumni: ananya / Demo@1234     Admin: admin / Admin@123
Admin page: verify or reject new registrations, post announcements, add events, delete records.

STRUCTURE
  model      Alumni, Event, Announcement, NetworkData
  service    AlumniOperations (interface), AlumniService, Validation, PasswordUtil (SHA-256 hashes)
  exception  InvalidAlumniException
  storage    XmlStore
  web        WebServer, Page
  app        Main (starts the website), TestRunner (valid/invalid input tests)
