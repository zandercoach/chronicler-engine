package coach.zander.chronicler.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** How an endeavor's events become its ways on the map; see {@link Endeavor#getWays()}. */
final class Ways {

  /** No way ends at this index any more. */
  private static final int CLOSED = -1;

  private Ways() {}

  static List<Way> of(List<Event> events) {
    return new Ways.Run().draw(events, false);
  }

  /** Whether the instance's joins match, event by event, the heroes who meet again. */
  static boolean joinsFit(List<Event> events) {
    try {
      new Ways.Run().draw(events, true);
      return true;
    } catch (IllegalStateException e) {
      return false;
    }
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
    for (Way way : of(events)) {
      for (Way.Step step : way.steps()) {
        if (step.miles() != null && step.members().contains(member)) {
          miles = miles == null ? step.miles() : step.miles().add(miles);
        }
      }
    }
    return miles;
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

  /** One pass over the events: what has been drawn so far, and where the ways end. */
  private static final class Run {
    private final List<Event> drawn = new ArrayList<Event>();
    private final List<String> ends = new ArrayList<String>();
    private final List<Way> ways = new ArrayList<Way>();
    private final List<Integer> lastOfWay = new ArrayList<Integer>();

    List<Way> draw(List<Event> events, boolean strict) {
      for (Event event : withWay(events)) {
        step(event, strict);
      }
      return ways;
    }

    private void step(Event event, boolean strict) {
      TreeMap<Integer, List<Member>> from = arrivals(event);
      int main = from.isEmpty() ? CLOSED : from.lastKey();
      List<String> line = line(event, main == CLOSED ? null : ends.get(main));
      List<Member> onMain = new ArrayList<Member>(event.getMembers());
      int joins = meetAgain(event, from, main, line.get(line.size() - 1), onMain);
      if (strict && event.hasLeg() && joins != event.joins().size()) {
        throw new IllegalStateException("joins do not fit");
      }
      int way = main == CLOSED ? CLOSED : lastOfWay.indexOf(main);
      if (way < 0) {
        ways.add(new Way());
        lastOfWay.add(CLOSED);
        way = ways.size() - 1;
      }
      ways.get(way).add(new Way.Step(event, onMain, event.getMiles()), line);
      lastOfWay.set(way, drawn.size());
      drawn.add(event);
      ends.add(line.get(line.size() - 1));
    }

    /**
     * Extends every other way the members come from the end of to {@code at}, and takes those who
     * come on it out of {@code onMain}; returns how many ways meet again.
     */
    private int meetAgain(
        Event event,
        TreeMap<Integer, List<Member>> from,
        int main,
        String at,
        List<Member> onMain) {
      int joins = 0;
      for (Map.Entry<Integer, List<Member>> arrival : from.entrySet()) {
        int way = lastOfWay.indexOf(arrival.getKey());
        if (arrival.getKey() != main && way >= 0) {
          MapLeg leg = joins < event.joins().size() ? event.joins().get(joins) : null;
          joins++;
          joinWay(way, event, arrival, leg, at);
          onMain.removeAll(arrival.getValue());
        }
      }
      return joins;
    }

    /** The other way, from its end to where the heroes meet again; it ends there. */
    private void joinWay(
        int way, Event event, Map.Entry<Integer, List<Member>> arrival, MapLeg leg, String at) {
      List<String> line = new ArrayList<String>();
      if (leg != null && !leg.getLine().isEmpty()) {
        line.addAll(List.of(leg.getLine().split(" ")));
      } else {
        line.add(ends.get(arrival.getKey()));
        line.add(at);
      }
      BigDecimal miles = leg == null ? null : leg.getMiles();
      ways.get(way).add(new Way.Step(event, arrival.getValue(), miles), line);
      lastOfWay.set(way, CLOSED);
    }

    /**
     * Where the event's members come from: index of the latest drawn event of each, with those who
     * come from it, oldest first. Members seen nowhere before are left out; an event without
     * members comes from the one before.
     */
    private TreeMap<Integer, List<Member>> arrivals(Event event) {
      TreeMap<Integer, List<Member>> from = new TreeMap<Integer, List<Member>>();
      if (event.getMembers().isEmpty() && !drawn.isEmpty()) {
        from.put(drawn.size() - 1, new ArrayList<Member>());
      }
      for (Member member : event.getMembers()) {
        for (int i = drawn.size() - 1; i >= 0; i--) {
          if (drawn.get(i).getMembers().contains(member)) {
            from.computeIfAbsent(i, k -> new ArrayList<Member>()).add(member);
            break;
          }
        }
      }
      return from;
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
  }
}
