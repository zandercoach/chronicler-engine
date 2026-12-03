package coach.zander.chronicler.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class WaysTest {

  private final Member alrik = member("Alrik");
  private final Member jorn = member("Jörn");

  @Test
  void eventsOfOneGroupMakeOneWay() {
    Endeavor endeavor = endeavor(event(0, 0, alrik, jorn), event(10, 0, alrik, jorn));

    assertThat(lines(endeavor)).containsExactly("0,0 10,0");
  }

  @Test
  void heroesWhoPartGetAWayEachWhileTheEventsStayInOrder() {
    Endeavor endeavor =
        endeavor(
            event(0, 0, alrik, jorn), event(10, 0, alrik), event(0, 10, jorn), event(20, 0, alrik));

    assertThat(lines(endeavor)).containsExactly("0,0 10,0 20,0", "0,0 0,10");
    assertThat(endeavor.getWays().get(1).getMemberNames()).isEqualTo("Jörn");
  }

  @Test
  void theyMeetAgainOnTheWayOfTheLatestOfThem() {
    Endeavor endeavor =
        endeavor(
            event(0, 0, alrik, jorn),
            event(10, 0, alrik),
            event(0, 10, jorn),
            event(5, 5, alrik, jorn));

    assertThat(lines(endeavor)).containsExactly("0,0 10,0 5,5", "0,0 0,10 5,5");
    assertThat(endeavor.getWays().get(0).getMemberNames()).isEqualTo("Alrik, Jörn");
    assertThat(endeavor.getWays().get(1).getMemberNames()).isEqualTo("Jörn");
  }

  @Test
  void afterMeetingAgainTheyTravelOnTogether() {
    Endeavor endeavor =
        endeavor(
            event(0, 0, alrik, jorn),
            event(10, 0, alrik),
            event(0, 10, jorn),
            event(5, 5, alrik, jorn),
            event(5, 9, alrik, jorn));

    assertThat(lines(endeavor)).containsExactly("0,0 10,0 5,5", "0,0 0,10 5,5 5,9");
  }

  @Test
  void aHeroWhoWasAwayForAWhileCatchesUpWithoutAWayOfTheirOwn() {
    Endeavor endeavor =
        endeavor(event(0, 0, alrik, jorn), event(10, 0, alrik), event(20, 0, alrik, jorn));

    assertThat(lines(endeavor)).containsExactly("0,0 10,0 20,0");
  }

  @Test
  void whoMeetsAgainTravelledTheJoinNotTheLeg() {
    Endeavor endeavor =
        endeavor(
            event(0, 0, alrik, jorn),
            event(10, 0, alrik),
            event(0, 10, jorn),
            event(5, 5, alrik, jorn));
    MapJoin join = new MapJoin();
    join.setMiles(new BigDecimal("4"));
    join.setLine("10,0 7,3 5,5");
    route(
        endeavor,
        leg("0", "0,0"),
        leg("10", "0,0 10,0"),
        leg("10", "0,0 0,10"),
        leg("6", "0,10 5,5"),
        join);

    assertThat(lines(endeavor)).containsExactly("0,0 10,0 7,3 5,5", "0,0 0,10 5,5");
    assertThat(endeavor.getMiles(alrik)).isEqualByComparingTo("14");
    assertThat(endeavor.getMiles(jorn)).isEqualByComparingTo("16");
  }

  @Test
  void joinsThatDoNotFitStopTheGenerator() {
    Endeavor endeavor = endeavor(event(0, 0, alrik), event(10, 0, alrik));
    MapRoute route = new MapRoute();
    route.getLegs().addAll(List.of(leg("0", "0,0"), leg("1", "0,0 10,0"), new MapJoin()));

    assertThatThrownBy(() -> endeavor.setMapRoute(route))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("joins");
  }

  @Test
  void anEventWithoutMembersContinuesFromTheOneBefore() {
    Endeavor endeavor = endeavor(event(0, 0, alrik), event(0, 10, jorn), event(5, 5));

    assertThat(lines(endeavor)).containsExactly("0,0", "0,10 5,5");
  }

  @Test
  void eventsWithoutAPointTakeNoPart() {
    Event withoutPoint = new Event();
    withoutPoint.add(jorn);
    Endeavor endeavor = endeavor(event(0, 0, alrik, jorn), withoutPoint, event(10, 0, jorn));

    assertThat(endeavor.getEventsWithWay()).hasSize(2);
    assertThat(lines(endeavor)).containsExactly("0,0 10,0");
  }

  @Test
  void legsReplaceTheLinesAndGiveEveryMemberTheirMiles() {
    Endeavor endeavor =
        endeavor(event(0, 0, alrik, jorn), event(10, 0, alrik, jorn), event(20, 0, jorn));
    route(endeavor, leg(null, "0,0"), leg("12.5", "0,0 5,1 10,0"), leg("7", "10,0 15,1 20,0"));

    assertThat(lines(endeavor)).containsExactly("0,0 5,1 10,0 15,1 20,0");
    assertThat(endeavor.getWays().get(0).getMiles()).isEqualByComparingTo("19.5");
    assertThat(endeavor.getMiles(alrik)).isEqualByComparingTo("12.5");
    assertThat(endeavor.getMiles(jorn)).isEqualByComparingTo("19.5");
    assertThat(endeavor.getMiles(member("Ylva"))).isNull();
    assertThat(endeavor.isMeasured()).isTrue();
  }

  @Test
  void aLegWithoutLineKeepsTheWaypoints() {
    Endeavor endeavor = endeavor(event(0, 0, alrik), event(10, 0, alrik));
    route(endeavor, leg("1", ""), leg("2", ""));

    assertThat(lines(endeavor)).containsExactly("0,0 10,0");
    assertThat(endeavor.getWays().get(0).getMiles()).isEqualByComparingTo("3");
  }

  @Test
  void withoutLengthsNothingIsMeasured() {
    Endeavor endeavor = endeavor(event(0, 0, alrik));

    assertThat(endeavor.isMeasured()).isFalse();
    assertThat(endeavor.getMiles(alrik)).isNull();
    assertThat(endeavor.getWays().get(0).getMiles()).isNull();
  }

  @Test
  void legsThatDoNotFitTheEventsStopTheGenerator() {
    Endeavor endeavor = endeavor(event(0, 0, alrik), event(10, 0, alrik));
    endeavor.setTitle("Der verlorene Zehnt");
    MapRoute route = new MapRoute();
    route.getLegs().add(leg("1", "0,0"));

    assertThatThrownBy(() -> endeavor.setMapRoute(route))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Der verlorene Zehnt")
        .hasMessageContaining("1 legs for 2 events");
  }

  private static List<String> lines(Endeavor endeavor) {
    return endeavor.getWays().stream().map(Way::getLine).toList();
  }

  private static void route(Endeavor endeavor, MapLeg... legs) {
    MapRoute route = new MapRoute();
    route.setEndeavor(endeavor);
    route.getLegs().addAll(List.of(legs));
    MapData map = new MapData();
    map.getRoutes().add(route);
    map.apply();
  }

  private static MapLeg leg(String miles, String line) {
    MapLeg leg = new MapLeg();
    leg.setMiles(miles == null ? null : new BigDecimal(miles));
    leg.setLine(line);
    return leg;
  }

  private static Member member(String name) {
    Member member = new Member();
    member.setName(name);
    return member;
  }

  private static Event event(int x, int y, Member... members) {
    Event event = new Event();
    for (Member member : members) {
      event.add(member);
    }
    Waypoint waypoint = new Waypoint();
    waypoint.setX(x);
    waypoint.setY(y);
    event.getWaypoints().add(waypoint);
    return event;
  }

  private static Endeavor endeavor(Event... events) {
    Endeavor endeavor = new Endeavor();
    for (Event event : events) {
      endeavor.add(event);
    }
    return endeavor;
  }
}
