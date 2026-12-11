

COLLEGE ALUMNI NETWORKING SYSTEM - Java Backend, Four Phases
==============================================================
Written in the same style as the lab reference (Smart Package Consolidation Assistant):
entity class with constructors/getters/setters/display method, validation with string handling,
packages (model, service, exception, app), an interface for operations, a custom exception, and a Scanner main.
Each phase is a separate folder that compiles and runs on its own. A JDK (Java 8 or newer) is the only requirement.

Phase1_CoreSetup/                  Core application setup and design
    Alumni.java       Module 1  entity: default + parameterized constructors, getters, setters, displayAlumni()
    Validation.java   Module 2  validation (trim, isEmpty, length, charAt, indexOf) for username, password, name, email, year
    Main.java         Module 3  Scanner based registration
    sample_output.txt real output of 4 runs        Run: run.bat  (or ./run.sh)

Phase2_Packages/                   Structured programming and reliability
    src/model/Alumni.java                      entity
    src/service/AlumniOperations.java          interface (validate, register, login, canConnect, search)
    src/service/AlumniService.java             implementation, in-memory ArrayList store
    src/exception/InvalidAlumniException.java  custom exception (empty username, weak password, invalid email, bad year, duplicate)
    src/app/Main.java                          menu: register, login, list, search, check batchmates
    sample_output.txt real output of 4 runs        Run: run.bat  (or ./run.sh)

Phase3_Web_HTML_CSS_XML/           HTML5 + CSS3 + XML web application with Java backend (see its README.txt)
    Run: run.bat  ->  http://localhost:8080        Logins: ananya / Demo@1234, admin / Admin@123

Phase4_Interface_Testing_Deployment/ Desktop Interface, Testing, and Deployment (see its README.txt)
    src/ui/AlumniDesktopApp.java               Swing GUI (Directory, Batchmates, Register, Login, Admin, Events)
    src/app/TestRunner.java                    18 automated unit and edge-case tests (Run: test.bat)
    dist/AlumniNetworkingSystem.jar            Standalone packaged executable JAR (Run: package.bat)
    database/schema.sql                        MySQL relational schema & seed data
    Run: run.bat                               Launches Desktop GUI Application

RUN IN VS CODE
  Install "Extension Pack for Java". Open ONE phase folder (File > Open Folder), then run:
  Phase 1: open Main.java > Run.
  Phase 2, 3, 4: open src/app/Main.java > Run.
  Or use the terminal inside that folder: run.bat (Windows) / ./run.sh (Mac, Linux).
.\run.bat
 .\run_project.bat

 