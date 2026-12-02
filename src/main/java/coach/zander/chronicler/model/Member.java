package coach.zander.chronicler.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlTransient;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;

@XmlAccessorType(XmlAccessType.FIELD)
public class Member extends Person {
  @XmlTransient private List<Event> events = new ArrayList<Event>();
  @XmlTransient private final SortedSet<Location> routePlaces = new TreeSet<Location>();

  /** Short reason a member has retired, e.g. "R.I.P."; a member with a status is retired. */
  @XmlAttribute private String status;

  /** One sentence explaining the status, shown with it on the member's page. */
  @XmlAttribute private String statusNote;

  /** Retired members keep their page but are not shown on the home page. */
  public boolean isRetired() {
    return status != null && !status.trim().isEmpty();
  }

  public String getStatus() {
    return status;
  }

  public String getStatusNote() {
    return statusNote;
  }

  public void add(Event event) {
    if (event != null) {
      events.add(event);
    }
  }

  @Override
  public List<Event> getEvents() {
    Collections.sort(events);
    return events;
  }

  /** A place this member's way passed through. */
  public void addRoutePlace(Location location) {
    if (location != null) {
      routePlaces.add(location);
    }
  }

  /** The places of this member's events and those their way passed through. */
  @Override
  public List<Location> getLocations() {
    SortedSet<Location> locations = new TreeSet<Location>(super.getLocations());
    locations.addAll(routePlaces);
    return new ArrayList<Location>(locations);
  }

  @Override
  public List<Member> getMembers() {
    List<Member> members = super.getMembers();
    members.remove(this);
    return members;
  }

  public void setEvents(List<Event> events) {
    this.events = events;
  }
}
