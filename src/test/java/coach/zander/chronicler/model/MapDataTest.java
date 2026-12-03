package coach.zander.chronicler.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class MapDataTest {

  @Test
  void anEndeavorWithoutRouteDrawsItsWaypointsThatHaveAPosition() {
    Endeavor endeavor = endeavorWith(point(60, 70), new Waypoint(), point(100, 100));

    assertThat(endeavor.getWays().get(0).getLine()).isEqualTo("60,70 100,100");
    assertThat(endeavor.isMeasured()).isFalse();
    assertThat(endeavor.getMapLink()).isNull();
  }

  @Test
  void anEndeavorWithoutAnyPositionDrawsNothing() {
    assertThat(endeavorWith(new Waypoint()).getWays()).isEmpty();
  }

  @Test
  void aRouteReplacesTheWaypointsAndBringsItsLengthsAndLink() {
    Endeavor endeavor = endeavorWith(point(60, 70), point(100, 100));
    MapRoute route = new MapRoute();
    route.setEndeavor(endeavor);
    MapLeg leg = new MapLeg();
    leg.setLine("\n  60,70   75.5,82\n 100,100 ");
    leg.setMiles(new BigDecimal("12.5"));
    route.getLegs().add(leg);
    route.setHref("https://atlas.example.org/route");
    Location place = new Location();
    MapPlace link = new MapPlace();
    link.setLocation(place);
    link.setHref("https://atlas.example.org/place");
    MapData map = new MapData();
    map.getRoutes().add(route);
    map.getPlaces().add(link);

    map.apply();

    assertThat(endeavor.getWays().get(0).getLine()).isEqualTo("60,70 75.5,82 100,100");
    assertThat(endeavor.getWays().get(0).getMiles()).isEqualByComparingTo("12.5");
    assertThat(endeavor.getMapLink().getHref()).isEqualTo("https://atlas.example.org/route");
    assertThat(endeavor.getMapLink().getText()).isNull();
    assertThat(place.getMapLink().getHref()).isEqualTo("https://atlas.example.org/place");
  }

  @Test
  void aRouteWithoutLineOrLinkKeepsTheWaypoints() {
    Endeavor endeavor = endeavorWith(point(60, 70));
    MapRoute route = new MapRoute();
    route.setEndeavor(endeavor);
    MapData map = new MapData();
    map.getRoutes().add(route);

    map.apply();

    assertThat(endeavor.getWays().get(0).getLine()).isEqualTo("60,70");
    assertThat(endeavor.getMapLink()).isNull();
  }

  @Test
  void findsEndeavorAndPlaceByTitleAndName() {
    Endeavor endeavor = endeavorWith(point(60, 70));
    endeavor.setTitle("Der verlorene Zehnt");
    Location place = new Location();
    place.setName("Graufurt");
    MapRoute route = new MapRoute();
    route.setEndeavorTitle("Der verlorene Zehnt");
    route.getLegs().add(new MapLeg());
    MapPlace link = new MapPlace();
    link.setLocationName("Graufurt");
    link.setHref("https://atlas.example.org/place");
    MapData map = new MapData();
    map.getRoutes().add(route);
    map.getPlaces().add(link);

    map.apply(List.of(endeavor), List.of(place));

    assertThat(endeavor.getEventsWithWay().get(0).getMiles()).isNull();
    assertThat(route.getEndeavor()).isSameAs(endeavor);
    assertThat(place.getMapLink().getHref()).isEqualTo("https://atlas.example.org/place");
  }

  @Test
  void aPlaceIsPlacedOnlyWithBothCoordinates() {
    Location place = new Location();
    place.setX(1);
    assertThat(place.isPlaced()).isFalse();
    place.setY(2);
    assertThat(place.isPlaced()).isTrue();
  }

  private static Waypoint point(int x, int y) {
    Waypoint waypoint = new Waypoint();
    waypoint.setX(x);
    waypoint.setY(y);
    return waypoint;
  }

  private static Endeavor endeavorWith(Waypoint... waypoints) {
    Event event = new Event();
    for (Waypoint waypoint : waypoints) {
      event.getWaypoints().add(waypoint);
    }
    Endeavor endeavor = new Endeavor();
    endeavor.add(event);
    return endeavor;
  }
}
