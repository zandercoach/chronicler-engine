package coach.zander.chronicler.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * One line of an endeavor on the map: events that each continue from the one before, travelled by
 * those who reached them on it. Heroes who part get a way each; see {@link Endeavor#getWays()}.
 */
public final class Way {

  /** One event reached on this way, by whom, and how far it was. */
  record Step(Event event, List<Member> members, BigDecimal miles) {}

  private final List<Step> steps = new ArrayList<Step>();
  private final List<String> points = new ArrayList<String>();

  /** The events reached on this way, in order. */
  public List<Event> getEvents() {
    List<Event> events = new ArrayList<Event>();
    for (Step step : steps) {
      events.add(step.event());
    }
    return events;
  }

  /** The line, {@code "x,y x,y ..."}. */
  public String getLine() {
    return String.join(" ", points);
  }

  /** Everyone who travelled on this way, by name. */
  public List<Member> getMembers() {
    SortedSet<Member> members = new TreeSet<Member>();
    for (Step step : steps) {
      members.addAll(step.members());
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

  /** The length in miles: its steps added up, or null when none has a length. */
  public BigDecimal getMiles() {
    BigDecimal miles = null;
    for (Step step : steps) {
      if (step.miles() != null) {
        miles = miles == null ? step.miles() : step.miles().add(miles);
      }
    }
    return miles;
  }

  List<Step> steps() {
    return steps;
  }

  void add(Step step, List<String> line) {
    steps.add(step);
    for (String point : line) {
      if (points.isEmpty() || !points.get(points.size() - 1).equals(point)) {
        points.add(point);
      }
    }
  }
}
