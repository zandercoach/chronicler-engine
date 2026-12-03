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
   * The endeavor's lines on the map, oldest first. Each event continues from the latest earlier
   * event with a way that one of its members was part of, so heroes who part get a way each and the
   * events can stay in the order they happened; an event without members continues from the one
   * before. An event that continues from the end of a way extends it; any other starts a way of its
   * own. Members who come from the end of another way meet the others again: that way is extended
   * to the event's last point and ends there. Events without a point to draw take no part.
   */
  public List<Way> getWays() {
    return Ways.of(events);
  }

  /** The events with at least one point to draw, in order: those a route has a leg for. */
  public List<Event> getEventsWithWay() {
    return Ways.withWay(events);
  }

  /** Whether the instance gives lengths for this endeavor. */
  public boolean isMeasured() {
    return Ways.measured(events);
  }

  /**
   * How far a member travelled in this endeavor: the lengths of the ways on which they reached the
   * events they were part of, added up; null when none of them has a length.
   */
  public BigDecimal getMiles(Member member) {
    return Ways.miles(events, member);
  }

  /** The way on another map, or null. */
  public MapLink getMapLink() {
    return mapLink;
  }

  /**
   * Hands each leg of the route, with the joins after it, to its event, in order.
   *
   * @throws IllegalStateException when the route has legs, but they do not match the events with a
   *     way: the map data is older than the endeavor
   */
  public void setMapRoute(MapRoute mapRoute) {
    List<List<MapLeg>> groups = mapRoute.legsWithJoins();
    if (groups.isEmpty()) {
      return;
    }
    List<Event> withWay = getEventsWithWay();
    if (groups.size() != withWay.size()) {
      throw stale(groups.size() + " legs for " + withWay.size() + " events with a way");
    }
    for (int i = 0; i < groups.size(); i++) {
      List<MapLeg> group = groups.get(i);
      withWay.get(i).setLeg(group.get(0));
      withWay.get(i).setJoins(new ArrayList<MapLeg>(group.subList(1, group.size())));
    }
    if (!Ways.joinsFit(events)) {
      throw stale("joins that do not match where the heroes meet again");
    }
  }

  private IllegalStateException stale(String what) {
    return new IllegalStateException(
        "Map data for \"" + getTitle() + "\" has " + what + ": generate it again.");
  }

  public void setMapLink(MapLink mapLink) {
    this.mapLink = mapLink;
  }

  public void setEvents(List<Event> events) {
    this.events = events;
  }
}
