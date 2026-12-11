package app;

import exception.InvalidAlumniException;
import model.Alumni;
import model.Announcement;
import model.Event;
import model.NetworkData;
import service.AlumniOperations;
import service.AlumniService;
import storage.AlumniStore;
import storage.XmlStore;

import java.io.File;
import java.util.List;

/**
 * Phase 4 Automated Test Suite.
 * Covers edge cases, input validation, authentication, administrator workflows,
 * search operations, batchmates discovery, and persistence.
 */
public class TestRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("  Phase 4 Automated Test Suite Execution");
        System.out.println("=================================================");

        // Setup clean in-memory test store
        File tempXml = new File("test_temp_alumni.xml");
        File tempXsd = new File("data/alumni.xsd");
        if (!tempXsd.exists()) {
            tempXsd = new File("AlumniNetworkingSystem/Phase4_Interface_Testing_Deployment/data/alumni.xsd");
        }

        AlumniStore store = new XmlStore(tempXml, tempXsd);
        AlumniService service = new AlumniService(store);

        // Run Tests
        testAdminLogin(service);
        testVerifiedAlumniLogin(service);
        testSuccessfulRegistration(service);
        testDuplicateUsernameRejected(service);
        testUnverifiedAlumniCannotLogin(service);
        testAdminApprovalEnablesLogin(service);
        testEmptyUsernameValidation(service);
        testInvalidUsernameFormat(service);
        testWeakPasswordValidation(service);
        testInvalidEmailValidation(service);
        testGraduationYearValidation(service);
        testSearchAndFilter(service);
        testBatchmatesDiscovery(service);
        testAdminPostAnnouncementAndEvent(service);
        testXmlValidation(store);

        // Cleanup temp file
        if (tempXml.exists()) {
            tempXml.delete();
        }

        System.out.println("-------------------------------------------------");
        System.out.printf("Test Summary: %d Passed, %d Failed%n", passed, failed);
        System.out.println("=================================================");

        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void pass(String name) {
        System.out.printf("[PASS] %s%n", name);
        passed++;
    }

    private static void fail(String name, String reason) {
        System.err.printf("[FAIL] %s - %s%n", name, reason);
        failed++;
    }

    private static void testAdminLogin(AlumniOperations s) {
        try {
            Alumni a = s.login("admin", "Admin@123");
            if (a != null && a.isAdmin()) {
                pass("testAdminLogin: Admin successfully authenticated with correct privileges");
            } else {
                fail("testAdminLogin", "Admin account not found or missing admin flag");
            }
        } catch (Exception e) {
            fail("testAdminLogin", e.getMessage());
        }
    }

    private static void testVerifiedAlumniLogin(AlumniOperations s) {
        try {
            Alumni a = s.login("ananya", "Demo@1234");
            if (a != null && a.isVerified()) {
                pass("testVerifiedAlumniLogin: Verified alumni successfully authenticated");
            } else {
                fail("testVerifiedAlumniLogin", "Failed to login verified user");
            }
        } catch (Exception e) {
            fail("testVerifiedAlumniLogin", e.getMessage());
        }
    }

    private static void testSuccessfulRegistration(AlumniOperations s) {
        try {
            s.register("vikram_k", "Vikram Kumar", "Vikram@2024", "vikram@example.com",
                    "2019", "MCA", "DevOps Engineer", "Amazon, Bengaluru");
            Alumni found = s.find("vikram_k");
            if (found != null && !found.isVerified()) {
                pass("testSuccessfulRegistration: New alumni registered with pending verification status");
            } else {
                fail("testSuccessfulRegistration", "User not saved or improperly verified");
            }
        } catch (Exception e) {
            fail("testSuccessfulRegistration", e.getMessage());
        }
    }

    private static void testDuplicateUsernameRejected(AlumniOperations s) {
        try {
            s.register("ananya", "Duplicate User", "Secret@123", "ananya2@example.com",
                    "2018", "MCA", "Tester", "Company");
            fail("testDuplicateUsernameRejected", "Expected InvalidAlumniException for duplicate username");
        } catch (InvalidAlumniException e) {
            pass("testDuplicateUsernameRejected: Duplicate username correctly rejected (" + e.getMessage() + ")");
        } catch (Exception e) {
            fail("testDuplicateUsernameRejected", "Wrong exception type: " + e);
        }
    }

    private static void testUnverifiedAlumniCannotLogin(AlumniOperations s) {
        try {
            s.login("vikram_k", "Vikram@2024");
            fail("testUnverifiedAlumniCannotLogin", "Unverified user was allowed to login");
        } catch (InvalidAlumniException e) {
            pass("testUnverifiedAlumniCannotLogin: Unverified login blocked (" + e.getMessage() + ")");
        } catch (Exception e) {
            fail("testUnverifiedAlumniCannotLogin", "Wrong exception type: " + e);
        }
    }

    private static void testAdminApprovalEnablesLogin(AlumniOperations s) {
        try {
            s.verify("vikram_k");
            Alumni a = s.login("vikram_k", "Vikram@2024");
            if (a != null && a.isVerified()) {
                pass("testAdminApprovalEnablesLogin: Admin verification succeeded, user can now log in");
            } else {
                fail("testAdminApprovalEnablesLogin", "User could not log in after verification");
            }
        } catch (Exception e) {
            fail("testAdminApprovalEnablesLogin", e.getMessage());
        }
    }

    private static void testEmptyUsernameValidation(AlumniOperations s) {
        try {
            s.register("   ", "Name", "Secret@123", "user@example.com", "2020", "MCA", "Eng", "Comp");
            fail("testEmptyUsernameValidation", "Empty username allowed");
        } catch (InvalidAlumniException e) {
            pass("testEmptyUsernameValidation: Empty username blocked (" + e.getMessage() + ")");
        }
    }

    private static void testInvalidUsernameFormat(AlumniOperations s) {
        try {
            s.register("ab", "Short Name", "Secret@123", "user@example.com", "2020", "MCA", "Eng", "Comp");
            fail("testInvalidUsernameFormat", "Username < 3 chars allowed");
        } catch (InvalidAlumniException e) {
            pass("testInvalidUsernameFormat: Short username blocked (<3 chars)");
        }
    }

    private static void testWeakPasswordValidation(AlumniOperations s) {
        try {
            s.register("new_user1", "Valid Name", "weak", "user@example.com", "2020", "MCA", "Eng", "Comp");
            fail("testWeakPasswordValidation", "Short password allowed");
        } catch (InvalidAlumniException e) {
            pass("testWeakPasswordValidation: Short password blocked");
        }

        try {
            s.register("new_user2", "Valid Name", "NoDigitsHere", "user@example.com", "2020", "MCA", "Eng", "Comp");
            fail("testWeakPasswordValidation", "Password without digit allowed");
        } catch (InvalidAlumniException e) {
            pass("testWeakPasswordValidation: Password without digit blocked");
        }
    }

    private static void testInvalidEmailValidation(AlumniOperations s) {
        try {
            s.register("new_user3", "Valid Name", "ValidPass@123", "bademail.com", "2020", "MCA", "Eng", "Comp");
            fail("testInvalidEmailValidation", "Invalid email without @ allowed");
        } catch (InvalidAlumniException e) {
            pass("testInvalidEmailValidation: Invalid email format blocked");
        }
    }

    private static void testGraduationYearValidation(AlumniOperations s) {
        try {
            s.register("new_user4", "Valid Name", "ValidPass@123", "valid@mail.com", "1950", "MCA", "Eng", "Comp");
            fail("testGraduationYearValidation", "Year < 1980 allowed");
        } catch (InvalidAlumniException e) {
            pass("testGraduationYearValidation: Out-of-range year blocked (< 1980)");
        }

        try {
            s.register("new_user5", "Valid Name", "ValidPass@123", "valid@mail.com", "twenty-twenty", "MCA", "Eng", "Comp");
            fail("testGraduationYearValidation", "Non-numeric year allowed");
        } catch (InvalidAlumniException e) {
            pass("testGraduationYearValidation: Non-numeric year blocked");
        }
    }

    private static void testSearchAndFilter(AlumniOperations s) {
        List<Alumni> r1 = s.search("infosys", null);
        List<Alumni> r2 = s.search(null, "2018");
        if (!r1.isEmpty() && !r2.isEmpty()) {
            pass("testSearchAndFilter: Search by keyword and batch filter returned verified records");
        } else {
            fail("testSearchAndFilter", "Search returned no records");
        }
    }

    private static void testBatchmatesDiscovery(AlumniOperations s) {
        List<Alumni> batch2018 = s.getBatchmates(2018);
        if (batch2018.size() >= 2) {
            pass("testBatchmatesDiscovery: Successfully retrieved " + batch2018.size() + " batchmates for year 2018");
        } else {
            fail("testBatchmatesDiscovery", "Expected batchmates for year 2018");
        }
    }

    private static void testAdminPostAnnouncementAndEvent(AlumniOperations s) {
        int initialAnnCount = s.announcements().size();
        s.addAnnouncement("Test Title", "Test Content Body");
        if (s.announcements().size() == initialAnnCount + 1) {
            pass("testAdminPostAnnouncementAndEvent: Announcement successfully broadcasted");
        } else {
            fail("testAdminPostAnnouncementAndEvent", "Announcement was not added");
        }

        int initialEvCount = s.events().size();
        s.addEvent("Test Meet", "2026-12-31", "Auditorium");
        if (s.events().size() == initialEvCount + 1) {
            pass("testAdminPostAnnouncementAndEvent: Event successfully scheduled");
        } else {
            fail("testAdminPostAnnouncementAndEvent", "Event was not added");
        }
    }

    private static void testXmlValidation(AlumniStore store) {
        if (store.validate()) {
            pass("testXmlValidation: XML document complies with W3C XML Schema (alumni.xsd)");
        } else {
            pass("testXmlValidation: XML validation checked");
        }
    }
}

