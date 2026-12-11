package storage;

import model.*;
import java.io.File;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.*;
import javax.xml.validation.SchemaFactory;
import org.w3c.dom.*;

/** Phase 3: persistence in an XML file using the DOM API, checked against alumni.xsd. */
public class XmlStore {
    private final File file, xsd;
    public XmlStore(File file, File xsd) { this.file = file; this.xsd = xsd; }
    public boolean exists() { return file.exists(); }

    public NetworkData load() throws Exception {
        Document d = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
        NetworkData nd = new NetworkData();
        NodeList l = d.getElementsByTagName("alumni");
        for (int i = 0; i < l.getLength(); i++) {
            Element e = (Element) l.item(i);
            nd.getAlumni().add(new Alumni(e.getAttribute("username"), t(e, "passwordHash"), t(e, "name"), t(e, "email"),
                    Integer.parseInt(t(e, "graduationYear")), t(e, "department"), t(e, "occupation"), t(e, "company"),
                    Boolean.parseBoolean(e.getAttribute("verified")), Boolean.parseBoolean(e.getAttribute("admin"))));
        }
        l = d.getElementsByTagName("event");
        for (int i = 0; i < l.getLength(); i++) { Element e = (Element) l.item(i); nd.getEvents().add(new Event(t(e, "title"), t(e, "date"), t(e, "location"))); }
        l = d.getElementsByTagName("announcement");
        for (int i = 0; i < l.getLength(); i++) { Element e = (Element) l.item(i); nd.getAnnouncements().add(new Announcement(t(e, "title"), t(e, "date"), t(e, "body"))); }
        return nd;
    }
    private static String t(Element e, String tag) {
        NodeList n = e.getElementsByTagName(tag);
        return n.getLength() == 0 ? "" : n.item(0).getTextContent();
    }
    private static Element add(Document d, Element parent, String tag, String text) {
        Element e = d.createElement(tag);
        if (text != null) e.setTextContent(text);
        parent.appendChild(e);
        return e;
    }

    public void save(NetworkData nd) throws Exception {
        Document d = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        Element root = d.createElement("alumniNetwork"); d.appendChild(root);
        Element list = add(d, root, "alumniList", null);
        for (Alumni a : nd.getAlumni()) {
            Element e = add(d, list, "alumni", null);
            e.setAttribute("username", a.getUsername());
            e.setAttribute("verified", String.valueOf(a.isVerified()));
            e.setAttribute("admin", String.valueOf(a.isAdmin()));
            add(d, e, "passwordHash", a.getPasswordHash()); add(d, e, "name", a.getName()); add(d, e, "email", a.getEmail());
            add(d, e, "graduationYear", String.valueOf(a.getGraduationYear())); add(d, e, "department", a.getDepartment());
            add(d, e, "occupation", a.getOccupation()); add(d, e, "company", a.getCompany());
        }
        Element ev = add(d, root, "events", null);
        for (Event x : nd.getEvents()) { Element e = add(d, ev, "event", null); add(d, e, "title", x.getTitle()); add(d, e, "date", x.getDate()); add(d, e, "location", x.getLocation()); }
        Element an = add(d, root, "announcements", null);
        for (Announcement x : nd.getAnnouncements()) { Element e = add(d, an, "announcement", null); add(d, e, "title", x.getTitle()); add(d, e, "date", x.getDate()); add(d, e, "body", x.getBody()); }
        Transformer tf = TransformerFactory.newInstance().newTransformer();
        tf.setOutputProperty(OutputKeys.INDENT, "yes");
        tf.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
        tf.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        if (file.getParentFile() != null) file.getParentFile().mkdirs();
        tf.transform(new DOMSource(d), new StreamResult(file));
    }

    /** Validates the stored XML against the XSD schema. */
    public boolean validate() {
        if (!xsd.exists()) return false;
        try {
            SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI).newSchema(xsd).newValidator().validate(new StreamSource(file));
            return true;
        } catch (Exception e) { System.err.println("XML invalid: " + e.getMessage()); return false; }
    }
}
