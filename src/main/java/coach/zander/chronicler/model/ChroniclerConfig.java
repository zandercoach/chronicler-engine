package coach.zander.chronicler.model;

import coach.zander.chronicler.model.xml.SchemaCheck;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlValue;
import java.io.File;

/** What makes one chronicle instance differ from another: read from {@code data/chronicler.xml}. */
@XmlRootElement(name = "chronicler")
@XmlAccessorType(XmlAccessType.FIELD)
public class ChroniclerConfig {

  @XmlAccessorType(XmlAccessType.FIELD)
  public static class Wiki {
    @XmlAttribute private String name;
    @XmlAttribute private String url;

    /** A file in the instance's img/ shown before every wiki link; optional. */
    @XmlAttribute private String icon;

    public String getName() {
      return name;
    }

    public String getUrl() {
      return url;
    }

    public String getIcon() {
      return icon;
    }
  }

  /** Where the instance's imprint and privacy notice live; linked from every page's footer. */
  @XmlAccessorType(XmlAccessType.FIELD)
  public static class Legal {
    @XmlAttribute private String imprint;
    @XmlAttribute private String privacy;

    public String getImprint() {
      return imprint;
    }

    public String getPrivacy() {
      return privacy;
    }
  }

  /**
   * The map. With enabled="true" the pages draw it with the instance's tiles (av_tiles/, a TMS
   * pyramid of 256-pixel tiles); maxZoom names the largest level, whose pixels are the coordinates
   * of the data. Otherwise the map page shows the element's text, if any.
   */
  @XmlAccessorType(XmlAccessType.FIELD)
  public static class MapPage {
    @XmlAttribute private Boolean enabled;
    @XmlAttribute private Integer minZoom;
    @XmlAttribute private Integer maxZoom;

    /** Credit for the map material, shown on the map; optional. */
    @XmlAttribute private String attribution;

    @XmlValue private String note;

    public boolean isEnabled() {
      return Boolean.TRUE.equals(enabled);
    }

    public int getMinZoom() {
      return minZoom == null ? 0 : minZoom;
    }

    public Integer getMaxZoom() {
      return maxZoom;
    }

    public String getAttribution() {
      return attribution;
    }

    public String getNote() {
      return note == null || note.trim().isEmpty() ? null : note.trim();
    }
  }

  @XmlElement private String title;
  @XmlElement private String welcome;
  @XmlElement private String copyright;
  @XmlElement private Wiki wiki;
  @XmlElement private Legal legal;
  @XmlElement private MapPage map;
  @XmlElement private ChronicleCalendar calendar;

  public static ChroniclerConfig load(File file) throws JAXBException {
    if (!file.isFile()) {
      throw new IllegalStateException("Instance configuration missing: " + file.getPath());
    }
    Unmarshaller unmarshaller =
        JAXBContext.newInstance(ChroniclerConfig.class).createUnmarshaller();
    SchemaCheck schemaCheck = SchemaCheck.attach(unmarshaller, SchemaCheck.CONFIG);
    ChroniclerConfig config = (ChroniclerConfig) unmarshaller.unmarshal(file);
    schemaCheck.failIfAny(file);
    config.requireComplete(file);
    return config;
  }

  /** What the schema cannot say: a calendar to count with, and the zoom range of an enabled map. */
  private void requireComplete(File file) {
    if (calendar == null || calendar.getMonths().isEmpty() || calendar.getEra() == null) {
      throw new IllegalStateException(
          "Instance configuration lacks a <calendar> with an era and months: " + file.getPath());
    }
    if (map != null && map.isEnabled() && map.getMaxZoom() == null) {
      throw new IllegalStateException(
          "Instance configuration enables the map without a maxZoom: " + file.getPath());
    }
  }

  public String getTitle() {
    return title;
  }

  public String getWelcome() {
    return welcome;
  }

  public String getCopyright() {
    return copyright;
  }

  public Wiki getWiki() {
    return wiki;
  }

  public Legal getLegal() {
    return legal;
  }

  public MapPage getMap() {
    return map;
  }

  public ChronicleCalendar getCalendar() {
    return calendar;
  }
}
