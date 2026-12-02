package coach.zander.chronicler.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlIDREF;

/** A link from a place to the same place on another map. */
@XmlAccessorType(XmlAccessType.FIELD)
public class MapPlace {

  @XmlIDREF @XmlAttribute private Location location;
  @XmlAttribute private String href;

  public Location getLocation() {
    return location;
  }

  public String getHref() {
    return href;
  }

  public void setLocation(Location location) {
    this.location = location;
  }

  public void setHref(String href) {
    this.href = href;
  }
}
