
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import java.io.File;

public class VulnerableXMLParser {

    public static void main(String[] args) {

        try {
            // Create XML parser with default settings
            DocumentBuilderFactory factory =
                DocumentBuilderFactory.newInstance();

            // No security restrictions configured
            DocumentBuilder builder =
                factory.newDocumentBuilder();

            // Parse citizen tax XML document
            Document document =
                File xmlFile = new File(
    args.length > 0 ? args[0] : "citizen-tax.xml"
);

Document document = builder.parse(xmlFile);

            System.out.println("XML processed successfully.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
