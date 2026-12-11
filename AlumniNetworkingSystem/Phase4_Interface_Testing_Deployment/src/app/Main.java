package app;

import service.AlumniOperations;
import service.AlumniService;
import storage.AlumniStore;
import storage.XmlStore;
import ui.AlumniDesktopApp;

import javax.swing.SwingUtilities;
import java.io.File;

/**
 * Main application launcher for Phase 4: Interface, Testing, and Deployment.
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("   College Alumni Networking System - Phase 4");
        System.out.println("=================================================");

        // Locate data store files (looking in current dir, data/, or parent directories)
        File xmlFile = locateFile("data/alumni.xml");
        File xsdFile = locateFile("data/alumni.xsd");

        System.out.println("XML Store : " + xmlFile.getAbsolutePath());
        System.out.println("XSD Schema: " + xsdFile.getAbsolutePath());

        AlumniStore store = new XmlStore(xmlFile, xsdFile);
        AlumniOperations service = new AlumniService(store);

        // Check if headless test runner requested
        if (args.length > 0 && "--test".equalsIgnoreCase(args[0])) {
            System.out.println("Running automated test suite...");
            TestRunner.main(args);
            return;
        }

        // Launch Desktop GUI
        SwingUtilities.invokeLater(() -> {
            try {
                AlumniDesktopApp app = new AlumniDesktopApp(service);
                app.setVisible(true);
            } catch (Exception e) {
                System.err.println("Failed to launch GUI: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    private static File locateFile(String relativePath) {
        File f = new File(relativePath);
        if (f.exists()) return f;

        // Try under Phase4 directory
        File p4 = new File("Phase4_Interface_Testing_Deployment/" + relativePath);
        if (p4.exists()) return p4;

        // Try under AlumniNetworkingSystem/Phase4_Interface_Testing_Deployment/
        File fullP4 = new File("AlumniNetworkingSystem/Phase4_Interface_Testing_Deployment/" + relativePath);
        if (fullP4.exists()) return fullP4;

        // Try Phase3 fallback data
        File p3 = new File("AlumniNetworkingSystem/Phase3_Web_HTML_CSS_XML/" + relativePath);
        if (p3.exists()) return p3;

        return f; // fallback
    }
}

