package coach.zander.chronicler.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlTransient;
import jakarta.xml.bind.annotation.XmlValue;
import java.math.BigDecimal;

/**
 * The line an endeavor took, in map pixels ({@code "x,y x,y ..."}), with its length in miles and an
 * optional link. Where it is given, the map draws it instead of the line through the waypoints.
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class MapRoute {

  /** The endeavor's title; resolved by {@link MapData#apply}, since titles are not unique IDs. */
  @XmlAttribute(name = "endeavor")
  private String endeavorTitle;

  @XmlTransient private Endeavor endeavor;
  @XmlAttribute private BigDecimal miles;
  @XmlAttribute private String href;
  @XmlValue private String line;

  public String getEndeavorTitle() {
    return endeavorTitle;
  }

  public Endeavor getEndeavor() {
    return endeavor;
  }

  public BigDecimal getMiles() {
    return miles;
  }

  public String getHref() {
    return href;
  }

  /** The points, separated by single spaces. */
  public String getLine() {
    return line == null ? "" : line.trim().replaceAll("\\s+", " ");
  }

  public void setEndeavor(Endeavor endeavor) {
    this.endeavor = endeavor;
    this.endeavorTitle = endeavor == null ? null : endeavor.getTitle();
  }

  public void setEndeavorTitle(String endeavorTitle) {
    this.endeavorTitle = endeavorTitle;
  }

  public void setMiles(BigDecimal miles) {
    this.miles = miles;
  }

  public void setHref(String href) {
    this.href = href;
  }

  public void setLine(String line) {
    this.line = line;
  }
}
