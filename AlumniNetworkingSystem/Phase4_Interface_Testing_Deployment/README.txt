PHASE 4 - INTERFACE, TESTING, AND DEPLOYMENT
========================================================================
Project: College Alumni Networking System
Backend: Core Java (JDK 17 LTS / Java 8+)
Interface: Java Swing Native Desktop GUI Application
Persistence: XML Database (DOM API + XSD Schema) & MySQL Schema (database/schema.sql)

1. OVERVIEW
------------------------------------------------------------------------
Phase 4 builds on the entity design (Phase 1), package architecture & exception
handling (Phase 2), and XML/data structures (Phase 3) by delivering:
1. Interface: A desktop GUI application supporting full registration, authentication,
   directory search, batchmates matching, announcements/events, and admin workflows.
2. Testing: Comprehensive automated test suite (app.TestRunner) covering 18 edge cases.
3. Deployment: Production-ready packaging into a standalone executable JAR
   (dist/AlumniNetworkingSystem.jar) with one-click run scripts.

2. HOW TO RUN
------------------------------------------------------------------------
Option A: One-Click Desktop App (Windows)
   Double-click: run.bat
   -> Launches the native Java Desktop GUI window.

Option B: Run Automated Test Suite (Windows)
   Double-click: test.bat
   -> Executes all 18 unit and edge-case tests with instant PASS/FAIL reporting.

Option C: Build & Package Standalone Executable JAR
   Double-click: package.bat
   -> Generates dist/AlumniNetworkingSystem.jar and dist/run-app.bat.

Option D: Run in VS Code
   1. Open Phase4_Interface_Testing_Deployment in VS Code.
   2. Open src/app/Main.java and click "Run".
   3. Or to run tests: open src/app/TestRunner.java and click "Run".

3. DEFAULT CREDENTIALS FOR TESTING & EVALUATION
------------------------------------------------------------------------
- Administrator:
    Username: admin
    Password: Admin@123
    Privileges: Approve pending registrations, reject/delete records,
                post campus announcements, schedule alumni events.

- Verified Alumnus:
    Username: ananya
    Password: Demo@1234
    Privileges: View directory, search by company/role, discover batchmates,
                view announcements and events, update own profile.

4. PACKAGE ARCHITECTURE
------------------------------------------------------------------------
model/
    Alumni.java            Core user entity with academic and professional fields
    Event.java             Campus event entity
    Announcement.java      College announcement entity
    NetworkData.java       Data aggregate container

exception/
    InvalidAlumniException.java Custom checked exception for validation & auth errors

service/
    AlumniOperations.java  Interface defining business contract
    AlumniService.java     Core service with search, validation, and auto-save
    Validation.java        String and regex-based input validation rules
    PasswordUtil.java      Cryptographic SHA-256 password hashing

storage/
    AlumniStore.java       Storage interface abstraction
    XmlStore.java          XML DOM implementation with XSD schema validation
    DatabaseConfig.java    MySQL JDBC configuration helper

ui/
    AlumniDesktopApp.java  Rich Java Swing GUI with 6 dedicated tabs:
                           - Alumni Directory (search & filter)
                           - Batchmates Finder
                           - Register New Alumni
                           - Login / My Profile
                           - Announcements & Events
                           - Administrator Management Portal

app/
    Main.java              Main application entry point
    TestRunner.java        18-test automated edge case test suite

database/
    schema.sql             Complete MySQL DDL & seed data script

dist/
    AlumniNetworkingSystem.jar Executable JAR ready for distribution
    run-app.bat                Standalone JAR launcher

