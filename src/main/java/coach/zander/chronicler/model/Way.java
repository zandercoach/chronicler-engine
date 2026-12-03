package coach.zander.chronicler.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * One line of an endeavor on the map: events that each continue from the one before, travelled by
 * their members. Heroes who part get a way each; see {@link Endeavor#getWays()}.
 */
public final class Way {

  private final List<Event> events = new ArrayList<Event>();
  private final List<String> points = new ArrayList<String>();

  /** The events of this way, in order. */
  public List<Event> getEvents() {
    return events;
  }

  /** The line, {@code "x,y x,y ..."}. */
  public String getLine() {
    return String.join(" ", points);
  }

  /** Everyone who travelled on this way, by name. */
  public List<Member> getMembers() {
    SortedSet<Member> members = new TreeSet<Member>();
    for (Event event : events) {
      members.addAll(event.getMembers());
    }
    return new ArrayList<Member>(members);
  }

  /** Their names, comma-separated. */
  public String getMemberNames() {
    List<String> names = new ArrayList<String>();
    for (Member member : getMembers()) {
      names.add(member.getName());
    }
    return String.join(", ", names);
  }

  /** The length in miles: the events' legs added up, or null when none has a length. */
  public BigDecimal getMiles() {
    BigDecimal miles = null;
    for (Event event : events) {
      if (event.getMiles() != null) {
        miles = miles == null ? event.getMiles() : event.getMiles().add(miles);
      }
    }
    return miles;
  }

  void add(Event event, List<String> line) {
    events.add(event);
    for (String point : line) {
      if (points.isEmpty() || !points.get(points.size() - 1).equals(point)) {
        points.add(point);
      }
    }
  }
}
