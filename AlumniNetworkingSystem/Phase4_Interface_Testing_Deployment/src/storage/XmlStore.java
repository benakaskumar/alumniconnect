package storage;

import model.Alumni;
import model.Announcement;
import model.Event;
import model.NetworkData;

import java.io.File;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.SchemaFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * Phase 4 XML Data Store: persistent storage using Java DOM API
 * with XSD schema validation.
 */
public class XmlStore implements AlumniStore {
    private final File file;
    private final File xsd;

    public XmlStore(File file, File xsd) {
        this.file = file;
        this.xsd = xsd;
    }

    @Override
    public boolean exists() {
        return file != null && file.exists();
    }

    @Override
    public NetworkData load() throws Exception {
        if (!exists()) {
            return new NetworkData();
        }
        Document d = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
        NetworkData nd = new NetworkData();

        NodeList alumniNodes = d.getElementsByTagName("alumni");
        for (int i = 0; i < alumniNodes.getLength(); i++) {
            Element e = (Element) alumniNodes.item(i);
            String username = e.getAttribute("username");
            boolean verified = Boolean.parseBoolean(e.getAttribute("verified"));
            boolean admin = Boolean.parseBoolean(e.getAttribute("admin"));
            nd.getAlumni().add(new Alumni(
                    username,
                    tagText(e, "passwordHash"),
                    tagText(e, "name"),
                    tagText(e, "email"),
                    Integer.parseInt(tagText(e, "graduationYear")),
                    tagText(e, "department"),
                    tagText(e, "occupation"),
                    tagText(e, "company"),
                    verified,
                    admin
            ));
        }

        NodeList eventNodes = d.getElementsByTagName("event");
        for (int i = 0; i < eventNodes.getLength(); i++) {
            Element e = (Element) eventNodes.item(i);
            nd.getEvents().add(new Event(tagText(e, "title"), tagText(e, "date"), tagText(e, "location")));
        }

        NodeList announcementNodes = d.getElementsByTagName("announcement");
        for (int i = 0; i < announcementNodes.getLength(); i++) {
            Element e = (Element) announcementNodes.item(i);
            nd.getAnnouncements().add(new Announcement(tagText(e, "title"), tagText(e, "date"), tagText(e, "body")));
        }

        return nd;
    }

    @Override
    public void save(NetworkData nd) throws Exception {
        Document d = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        Element root = d.createElement("alumniNetwork");
        d.appendChild(root);

        Element list = addElement(d, root, "alumniList", null);
        for (Alumni a : nd.getAlumni()) {
            Element e = addElement(d, list, "alumni", null);
            e.setAttribute("username", a.getUsername());
            e.setAttribute("verified", String.valueOf(a.isVerified()));
            e.setAttribute("admin", String.valueOf(a.isAdmin()));
            addElement(d, e, "passwordHash", a.getPasswordHash());
            addElement(d, e, "name", a.getName());
            addElement(d, e, "email", a.getEmail());
            addElement(d, e, "graduationYear", String.valueOf(a.getGraduationYear()));
            addElement(d, e, "department", a.getDepartment());
            addElement(d, e, "occupation", a.getOccupation());
            addElement(d, e, "company", a.getCompany());
        }

        Element ev = addElement(d, root, "events", null);
        for (Event x : nd.getEvents()) {
            Element e = addElement(d, ev, "event", null);
            addElement(d, e, "title", x.getTitle());
            addElement(d, e, "date", x.getDate());
            addElement(d, e, "location", x.getLocation());
        }

        Element an = addElement(d, root, "announcements", null);
        for (Announcement x : nd.getAnnouncements()) {
            Element e = addElement(d, an, "announcement", null);
            addElement(d, e, "title", x.getTitle());
            addElement(d, e, "date", x.getDate());
            addElement(d, e, "body", x.getBody());
        }

        Transformer tf = TransformerFactory.newInstance().newTransformer();
        tf.setOutputProperty(OutputKeys.INDENT, "yes");
        tf.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
        tf.setOutputProperty(OutputKeys.ENCODING, "UTF-8");

        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        tf.transform(new DOMSource(d), new StreamResult(file));
    }

    @Override
    public boolean validate() {
        if (xsd == null || !xsd.exists()) return false;
        try {
            SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI)
                    .newSchema(xsd)
                    .newValidator()
                    .validate(new StreamSource(file));
            return true;
        } catch (Exception e) {
            System.err.println("XML schema validation failed: " + e.getMessage());
            return false;
        }
    }

    private static String tagText(Element e, String tag) {
        NodeList n = e.getElementsByTagName(tag);
        return n.getLength() == 0 ? "" : n.item(0).getTextContent();
    }

    private static Element addElement(Document d, Element parent, String tag, String text) {
        Element e = d.createElement(tag);
        if (text != null) e.setTextContent(text);
        parent.appendChild(e);
        return e;
    }
}

