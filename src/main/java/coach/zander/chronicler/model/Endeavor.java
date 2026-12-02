package coach.zander.chronicler.model;

import jakarta.xml.bind.Unmarshaller;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlIDREF;
import jakarta.xml.bind.annotation.XmlTransient;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;

public class Endeavor extends ChroniclerActivity {
  @XmlElement(name = "event")
  private List<Event> events = new ArrayList<Event>();

  @XmlIDREF
  @XmlElement(name = "session")
  private final List<Session> sessions = new ArrayList<Session>();

  @XmlTransient private MapRoute mapRoute;
  @XmlTransient private MapLink mapLink;

  public void add(Event event) {
    if (event != null) {
      events.add(event);
      event.setEndeavor(this);
    }
  }

  /** Called by JAXB: every event and its waypoints learn the endeavor they belong to. */
  void afterUnmarshal(Unmarshaller unmarshaller, Object parent) {
    for (Event event : events) {
      event.setEndeavor(this);
      for (Waypoint waypoint : event.getWaypoints()) {
        waypoint.setEndeavor(this);
        waypoint.setEvent(event);
      }
    }
  }

  public List<Event> getEvents() {
    return events;
  }

  public List<Member> getMembers() {
    SortedSet<Member> members = new TreeSet<Member>();
    for (Event eevent : events) {
      members.addAll(eevent.getMembers());
    }
    return new ArrayList<Member>(members);
  }

  public List<Creature> getCreatures() {
    SortedSet<Creature> creatures = new TreeSet<Creature>();
    for (Event e : events) {
      creatures.addAll(e.getCreatures());
    }
    return new ArrayList<Creature>(creatures);
  }

  public List<Stakeholder> getStakeholders() {
    SortedSet<Stakeholder> stakeholders = new TreeSet<Stakeholder>();
    for (Event e : events) {
      stakeholders.addAll(e.getStakeholders());
    }
    return new ArrayList<Stakeholder>(stakeholders);
  }

  public List<Location> getLocations() {
    SortedSet<Location> locations = new TreeSet<Location>();
    Location last = null;
    for (Event e : getEvents()) {
      Location location = e.getLocation();
      if (location != null && !location.equals(last)) {
        locations.add(location);
        last = location;
      }
    }
    for (Waypoint waypoint : getWaypoints()) {
      if (waypoint.getLocation() != null) {
        locations.add(waypoint.getLocation());
      }
    }
    return new ArrayList<Location>(locations);
  }

  public List<Session> getSessions() {
    return sessions;
  }

  /** The whole route in order: the ways of the events, one after the other. */
  public List<Waypoint> getWaypoints() {
    List<Waypoint> route = new ArrayList<Waypoint>();
    for (Event event : events) {
      route.addAll(event.getWaypoints());
    }
    return route;
  }

  /**
   * The line the map draws for this endeavor, {@code "x,y x,y ..."}: the instance's own line where
   * it gives one, otherwise the waypoints that have a position. Null when there is nothing to draw.
   */
  public String getMapLine() {
    if (mapRoute != null && !mapRoute.getLine().isEmpty()) {
      return mapRoute.getLine();
    }
    StringBuilder line = new StringBuilder();
    for (Waypoint waypoint : getWaypoints()) {
      if (waypoint.getX() != null && waypoint.getY() != null) {
        if (line.length() > 0) {
          line.append(' ');
        }
        line.append(waypoint.getX()).append(',').append(waypoint.getY());
      }
    }
    return line.length() == 0 ? null : line.toString();
  }

  /** The length of the way in miles, or null when the instance gives none. */
  public BigDecimal getMiles() {
    return mapRoute == null ? null : mapRoute.getMiles();
  }

  /** The way on another map, or null. */
  public MapLink getMapLink() {
    return mapLink;
  }

  public void setMapRoute(MapRoute mapRoute) {
    this.mapRoute = mapRoute;
  }

  public void setMapLink(MapLink mapLink) {
    this.mapLink = mapLink;
  }

  public void setEvents(List<Event> events) {
    this.events = events;
  }
}
