package coach.zander.chronicler.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** How an endeavor's events become its ways on the map; see {@link Endeavor#getWays()}. */
final class Ways {

  private Ways() {}

  static List<Way> of(List<Event> events) {
    List<Event> drawn = new ArrayList<Event>();
    List<String> ends = new ArrayList<String>();
    List<Way> ways = new ArrayList<Way>();
    List<Integer> lastOfWay = new ArrayList<Integer>();
    for (Event event : withWay(events)) {
      int from = continuesFrom(event, drawn);
      List<String> line = line(event, from < 0 ? null : ends.get(from));
      int index = from < 0 ? -1 : lastOfWay.indexOf(from);
      if (index < 0) {
        ways.add(new Way());
        lastOfWay.add(drawn.size());
        index = ways.size() - 1;
      }
      ways.get(index).add(event, line);
      lastOfWay.set(index, drawn.size());
      drawn.add(event);
      ends.add(line.get(line.size() - 1));
    }
    return ways;
  }

  static List<Event> withWay(List<Event> events) {
    List<Event> withWay = new ArrayList<Event>();
    for (Event event : events) {
      if (!points(event).isEmpty()) {
        withWay.add(event);
      }
    }
    return withWay;
  }

  static boolean measured(List<Event> events) {
    for (Event event : events) {
      if (event.getMiles() != null) {
        return true;
      }
    }
    return false;
  }

  static BigDecimal miles(List<Event> events, Member member) {
    BigDecimal miles = null;
    for (Event event : events) {
      if (event.getMiles() != null && event.getMembers().contains(member)) {
        miles = miles == null ? event.getMiles() : event.getMiles().add(miles);
      }
    }
    return miles;
  }

  /** The way to an event: the instance's leg, else from {@code start} through its waypoints. */
  private static List<String> line(Event event, String start) {
    List<String> line = new ArrayList<String>();
    if (event.legLine() != null) {
      line.addAll(List.of(event.legLine().split(" ")));
      return line;
    }
    if (start != null) {
      line.add(start);
    }
    line.addAll(points(event));
    return line;
  }

  /** Index in {@code drawn} of the event this one continues from, or -1 for none. */
  private static int continuesFrom(Event event, List<Event> drawn) {
    if (event.getMembers().isEmpty()) {
      return drawn.size() - 1;
    }
    for (int i = drawn.size() - 1; i >= 0; i--) {
      if (shareAMember(event, drawn.get(i))) {
        return i;
      }
    }
    return -1;
  }

  private static boolean shareAMember(Event one, Event other) {
    for (Member member : one.getMembers()) {
      if (other.getMembers().contains(member)) {
        return true;
      }
    }
    return false;
  }

  private static List<String> points(Event event) {
    List<String> points = new ArrayList<String>();
    for (Waypoint waypoint : event.getWaypoints()) {
      if (waypoint.getX() != null && waypoint.getY() != null) {
        points.add(waypoint.getX() + "," + waypoint.getY());
      }
    }
    return points;
  }
}
