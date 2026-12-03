package coach.zander.chronicler.beans;

import coach.zander.chronicler.model.ChroniclerConfig;
import coach.zander.chronicler.model.Endeavor;
import coach.zander.chronicler.model.Session;
import coach.zander.chronicler.model.Way;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/** Instance-wide values every page needs: the configuration plus the years the sessions span. */
public class SiteBean {
  private final ChroniclerConfig config;
  private final String years;

  public SiteBean(ChroniclerConfig config, List<Session> sessions) {
    this.config = config;
    this.years = yearsOf(sessions);
  }

  private static String yearsOf(List<Session> sessions) {
    Integer first = null;
    Integer last = null;
    if (sessions != null) {
      for (Session session : sessions) {
        int year = yearOf(session.getDate());
        first = first == null ? year : Math.min(first, year);
        last = last == null ? year : Math.max(last, year);
      }
    }
    if (first == null) {
      return "";
    }
    return first.equals(last) ? String.valueOf(first) : first + " - " + last;
  }

  private static int yearOf(Date date) {
    Calendar calendar = Calendar.getInstance();
    calendar.setTime(date);
    return calendar.get(Calendar.YEAR);
  }

  public String getTitle() {
    return config.getTitle();
  }

  public String getWelcome() {
    return config.getWelcome();
  }

  public String getCopyright() {
    return config.getCopyright();
  }

  public String getWikiName() {
    return config.getWiki() == null ? null : config.getWiki().getName();
  }

  /** The instance's icon for wiki links, a file in its img/, or null for the engine's own. */
  public String getWikiIcon() {
    return config.getWiki() == null ? null : config.getWiki().getIcon();
  }

  /** "2011 - 2025", or a single year when all sessions fall into one. */
  public String getYears() {
    return years;
  }

  /** Whether the pages draw the map; only when the instance enables it. */
  public boolean isMapEnabled() {
    return config.getMap() != null && config.getMap().isEnabled();
  }

  /** The text the map page shows instead of the map, or null. */
  public String getMapNote() {
    return config.getMap() == null ? null : config.getMap().getNote();
  }

  public int getMapMinZoom() {
    return config.getMap() == null ? 0 : config.getMap().getMinZoom();
  }

  /** The largest zoom level of the tiles; its pixels are the coordinates of the data. */
  public Integer getMapMaxZoom() {
    return config.getMap() == null ? null : config.getMap().getMaxZoom();
  }

  /** Credit for the map material, or null. */
  public String getMapAttribution() {
    return config.getMap() == null ? null : config.getMap().getAttribution();
  }

  /**
   * How far the heroes travelled in an endeavor: one length when they all travelled the same, e.g.
   * "1.235 Meilen", otherwise one line per length with those who travelled it, longest first, e.g.
   * "Alrik, Jörn: 1.235 Meilen". Empty when the endeavor has no lengths.
   */
  public List<String> miles(Endeavor endeavor) {
    return Miles.byMember(endeavor);
  }

  /** The length of a way on the map, e.g. "1.235 Meilen", or null. */
  public String miles(Way way) {
    return Miles.format(way.getMiles());
  }

  /** URL of the imprint, or null when the instance configures none. */
  public String getImprint() {
    return config.getLegal() == null ? null : config.getLegal().getImprint();
  }

  /** URL of the privacy notice, or null when the instance configures none. */
  public String getPrivacy() {
    return config.getLegal() == null ? null : config.getLegal().getPrivacy();
  }
}
