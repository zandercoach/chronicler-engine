package coach.zander.chronicler.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElements;
import jakarta.xml.bind.annotation.XmlTransient;
import java.util.ArrayList;
import java.util.List;

/**
 * The way an endeavor took: a leg per event with a way, in the events' order, each followed by a
 * join for every group of heroes who meet the others again there, and an optional link. Where it is
 * given, the map draws its legs instead of the lines through the waypoints.
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class MapRoute {

  /** The endeavor's title; resolved by {@link MapData#apply}, since titles are not unique IDs. */
  @XmlAttribute(name = "endeavor")
  private String endeavorTitle;

  @XmlTransient private Endeavor endeavor;
  @XmlAttribute private String href;

  /** Legs and joins in document order: each join belongs to the leg before it. */
  @XmlElements({
    @XmlElement(name = "leg", type = MapLeg.class),
    @XmlElement(name = "join", type = MapJoin.class)
  })
  private final List<MapLeg> legs = new ArrayList<MapLeg>();

  public String getEndeavorTitle() {
    return endeavorTitle;
  }

  public Endeavor getEndeavor() {
    return endeavor;
  }

  public String getHref() {
    return href;
  }

  public List<MapLeg> getLegs() {
    return legs;
  }

  /** Each leg with the joins after it. */
  List<List<MapLeg>> legsWithJoins() {
    List<List<MapLeg>> groups = new ArrayList<List<MapLeg>>();
    for (MapLeg leg : legs) {
      if (!(leg instanceof MapJoin) || groups.isEmpty()) {
        groups.add(new ArrayList<MapLeg>());
      }
      groups.get(groups.size() - 1).add(leg);
    }
    return groups;
  }

  public void setEndeavor(Endeavor endeavor) {
    this.endeavor = endeavor;
    this.endeavorTitle = endeavor == null ? null : endeavor.getTitle();
  }

  public void setEndeavorTitle(String endeavorTitle) {
    this.endeavorTitle = endeavorTitle;
  }

  public void setHref(String href) {
    this.href = href;
  }
}
