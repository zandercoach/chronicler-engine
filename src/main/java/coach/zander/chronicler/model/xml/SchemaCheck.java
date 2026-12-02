package coach.zander.chronicler.model.xml;

import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;
import jakarta.xml.bind.ValidationEvent;
import jakarta.xml.bind.ValidationEventHandler;
import jakarta.xml.bind.ValidationEventLocator;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import javax.xml.XMLConstants;
import javax.xml.validation.SchemaFactory;
import org.xml.sax.SAXException;

/**
 * Validates what an unmarshaller reads against one of the engine's schemas and collects every
 * violation, so that a data author sees all of them at once instead of one per run.
 */
public final class SchemaCheck implements ValidationEventHandler {
  /** The chronicle's data: data.xml with its entity files. */
  public static final String DATA = "/schema/chronicler-data.xsd";

  /** The instance configuration: chronicler.xml. */
  public static final String CONFIG = "/schema/chronicler.xsd";

  private final List<String> problems = new ArrayList<String>();

  private SchemaCheck() {}

  /** Lets the unmarshaller validate against the schema; call {@link #failIfAny} afterwards. */
  public static SchemaCheck attach(Unmarshaller unmarshaller, String schema) throws JAXBException {
    URL resource = SchemaCheck.class.getResource(schema);
    if (resource == null) {
      throw new IllegalStateException("Schema missing from the engine: " + schema);
    }
    try {
      unmarshaller.setSchema(
          SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI).newSchema(resource));
    } catch (SAXException e) {
      throw new IllegalStateException("Schema unreadable: " + schema, e);
    }
    SchemaCheck check = new SchemaCheck();
    unmarshaller.setEventHandler(check);
    return check;
  }

  @Override
  public boolean handleEvent(ValidationEvent event) {
    problems.add(where(event.getLocator()) + event.getMessage());
    return true;
  }

  /** Stops with every violation found while reading, if there was any. */
  public void failIfAny(File file) {
    if (!problems.isEmpty()) {
      throw new IllegalStateException(
          file.getPath()
              + " does not match the engine's schema ("
              + problems.size()
              + "):\n  "
              + String.join("\n  ", problems));
    }
  }

  private static String where(ValidationEventLocator locator) {
    if (locator == null || locator.getLineNumber() < 0) {
      return "";
    }
    URL url = locator.getURL();
    String file = url == null ? "" : new File(url.getPath()).getName() + ":";
    return file + locator.getLineNumber() + ": ";
  }
}
