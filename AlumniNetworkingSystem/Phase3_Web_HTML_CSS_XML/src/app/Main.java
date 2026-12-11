package app;

import service.*;
import storage.XmlStore;
import web.WebServer;
import java.io.File;

/** Phase 3 entry point: starts the website. Usage: java app.Main [port] */
public class Main {
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        XmlStore store = new XmlStore(new File("data/alumni.xml"), new File("data/alumni.xsd"));
        new WebServer(new AlumniService(store), new File("web")).start(port);
    }
}
