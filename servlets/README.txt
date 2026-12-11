COLLEGE ALUMNI NETWORKING SYSTEM - SERVLET ARCHITECTURE
========================================================================
Standard Java EE / Jakarta Servlets for Web Application Deployment

1. OVERVIEW OF SERVLETS
------------------------------------------------------------------------
File                     URL Pattern(s)         Methods      Purpose
------------------------------------------------------------------------
LoginServlet.java        /login                 GET, POST    Alumni & Admin authentication; creates HttpSession
RegisterServlet.java     /register              GET, POST    Alumni registration with input validation
DirectoryServlet.java    /directory             GET          Searchable alumni directory with filters (name, company, year)
BatchmatesServlet.java   /batchmates            GET          Find batchmates graduating in the same year
AdminServlet.java        /admin, /admin/*       GET, POST    Admin verification of registrations, delete, events, announcements
EventServlet.java        /events                GET          View upcoming alumni meets and campus announcements
LogoutServlet.java       /logout                GET, POST    Terminates session (session.invalidate) and redirects

2. DEPLOYMENT DESCRIPTOR (WEB-INF/web.xml)
------------------------------------------------------------------------
Located at:
- servlets/WEB-INF/web.xml
- AlumniNetworkingSystem/Phase3_Web_HTML_CSS_XML/web/WEB-INF/web.xml

Defines standard <servlet>, <servlet-name>, <servlet-class>, <servlet-mapping>,
session-timeout (30 minutes), and welcome-file-list.

3. HOW SERVLETS ARE USED IN THIS PROJECT
------------------------------------------------------------------------
- Integrated in Phase 3 Web application:
    AlumniNetworkingSystem/Phase3_Web_HTML_CSS_XML/src/servlet/
- Supported with standard javax.servlet API in lib/javax.servlet-api.jar
- Compatible with Apache Tomcat 8 / 9 / 10 (with Jakarta EE translation),
  Eclipse Dynamic Web Project, NetBeans, and IntelliJ IDEA.

