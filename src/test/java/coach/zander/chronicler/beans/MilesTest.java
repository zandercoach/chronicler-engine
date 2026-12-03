package coach.zander.chronicler.beans;

import static org.assertj.core.api.Assertions.assertThat;

import coach.zander.chronicler.model.ChronicleCalendar;
import coach.zander.chronicler.model.ChronicleDate;
import coach.zander.chronicler.model.Endeavor;
import coach.zander.chronicler.model.Event;
import coach.zander.chronicler.model.MapData;
import coach.zander.chronicler.model.MapLeg;
import coach.zander.chronicler.model.MapRoute;
import coach.zander.chronicler.model.Member;
import coach.zander.chronicler.model.Waypoint;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class MilesTest {

  private static final ChronicleCalendar CALENDAR =
      new ChronicleCalendar(
          "n. F.", null, List.of(new ChronicleCalendar.Month("NEB", "Nebelmond", 30)));

  private final Member alrik = member("Alrik");
  private final Member jorn = member("Jörn");
  private final Member ylva = member("Ylva");

  @Test
  void showsWholeMilesWithGermanGrouping() {
    assertThat(Miles.format(new BigDecimal("1234.5"))).isEqualTo("1.235 Meilen");
    assertThat(Miles.format(new BigDecimal("0.4"))).isEqualTo("0 Meilen");
    assertThat(Miles.format(null)).isNull();
  }

  @Test
  void heroesWhoTravelledTheSameShareOneLengthWithoutNames() {
    Endeavor endeavor = measured(event("364.64", alrik, jorn));

    assertThat(Miles.byMember(endeavor)).containsExactly("365 Meilen");
  }

  @Test
  void heroesWhoTravelledDifferentlyGetALineEachLongestFirst() {
    Endeavor endeavor =
        measured(event("100", alrik, jorn, ylva), event("50.4", jorn), event("50.2", ylva));

    assertThat(Miles.byMember(endeavor))
        .containsExactly("Jörn, Ylva: 150 Meilen", "Alrik: 100 Meilen");
  }

  @Test
  void aHeroWithoutAMeasuredWayIsLeftOut() {
    Event stayedBehind = new Event();
    stayedBehind.add(ylva);
    Endeavor endeavor = measured(event("100", alrik, jorn));
    endeavor.add(stayedBehind);

    assertThat(Miles.byMember(endeavor)).containsExactly("Alrik, Jörn: 100 Meilen");
  }

  @Test
  void anEndeavorWithoutLengthsShowsNone() {
    assertThat(Miles.byMember(new Endeavor())).isEmpty();
  }

  @Test
  void theMapPageAddsUpEveryHeroFarthestFirst() {
    Endeavor first = measured(event("300", alrik, jorn));
    Endeavor second = measured(event("10", alrik), event("20", jorn));
    MapBean bean = new MapBean();
    bean.setEndeavors(List.of(first, new Endeavor(), second));

    assertThat(bean.getTravellers()).containsExactly(jorn, alrik);
    assertThat(bean.miles(jorn)).isEqualTo("320 Meilen");
    assertThat(bean.getMeasuredCount()).isEqualTo(2);
  }

  @Test
  void theMapPageHasNoTravellersWithoutLengths() {
    MapBean bean = new MapBean();
    bean.setEndeavors(List.of(new Endeavor()));

    assertThat(bean.getTravellers()).isEmpty();
    assertThat(bean.getMeasuredCount()).isZero();
  }

  @Test
  void theHeroPageShowsEachEndeavorAndTheTotal() throws Exception {
    Endeavor first = measured(event("300", alrik, jorn));
    Endeavor second = measured(event("10.4", alrik));
    int day = 1;
    for (Endeavor endeavor : List.of(first, second)) {
      ChronicleDate date = new ChronicleDate(CALENDAR, day++, 1, 1001, false);
      endeavor.setDate(date);
      for (Event event : endeavor.getEvents()) {
        event.setDate(date);
        alrik.add(event);
      }
    }
    MemberBean bean = new MemberBean();
    bean.setMember(alrik);

    assertThat(bean.miles(second)).isEqualTo("10 Meilen");
    assertThat(bean.getTotalMiles()).isEqualTo("310 Meilen");
  }

  private static Member member(String name) {
    Member member = new Member();
    member.setName(name);
    return member;
  }

  private static Event event(String miles, Member... members) {
    Event event = new Event();
    for (Member member : members) {
      event.add(member);
    }
    Waypoint waypoint = new Waypoint();
    waypoint.setX(1);
    waypoint.setY(1);
    event.getWaypoints().add(waypoint);
    MapLeg leg = new MapLeg();
    leg.setMiles(new BigDecimal(miles));
    event.setLeg(leg);
    return event;
  }

  private static Endeavor measured(Event... events) {
    Endeavor endeavor = new Endeavor();
    MapRoute route = new MapRoute();
    route.setEndeavor(endeavor);
    for (Event event : events) {
      endeavor.add(event);
    }
    MapData map = new MapData();
    map.getRoutes().add(route);
    map.apply();
    return endeavor;
  }
}
