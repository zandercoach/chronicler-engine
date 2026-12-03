package coach.zander.chronicler.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlValue;
import java.math.BigDecimal;

/**
 * The way to one event, in map pixels ({@code "x,y x,y ..."}), from where its heroes came from,
 * with its length in miles. A route has one per event with a way, in the events' order.
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class MapLeg {

  @XmlAttribute private BigDecimal miles;
  @XmlValue private String line;

  public BigDecimal getMiles() {
    return miles;
  }

  /** The points, separated by single spaces. */
  public String getLine() {
    return line == null ? "" : line.trim().replaceAll("\\s+", " ");
  }

  public void setMiles(BigDecimal miles) {
    this.miles = miles;
  }

  public void setLine(String line) {
    this.line = line;
  }
}
