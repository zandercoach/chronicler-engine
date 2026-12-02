package coach.zander.chronicler.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlTransient;

/** A link from a place to the same place on another map. */
@XmlAccessorType(XmlAccessType.FIELD)
public class MapPlace {

  /** The location's name; resolved by {@link MapData#apply}, since names are not unique IDs. */
  @XmlAttribute(name = "location")
  private String locationName;

  @XmlTransient private Location location;
  @XmlAttribute private String href;

  public String getLocationName() {
    return locationName;
  }

  public Location getLocation() {
    return location;
  }

  public String getHref() {
    return href;
  }

  public void setLocation(Location location) {
    this.location = location;
    this.locationName = location == null ? null : location.getName();
  }

  public void setLocationName(String locationName) {
    this.locationName = locationName;
  }

  public void setHref(String href) {
    this.href = href;
  }
}
