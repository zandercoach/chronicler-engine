package coach.zander.chronicler.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class WaypointTest {

  @Test
  void aPlaceGivesItsCoordinates() {
    Location place = new Location();
    place.setName("Mühlbach");
    place.setX(400);
    place.setY(300);
    Waypoint waypoint = new Waypoint();
    waypoint.setLocation(place);

    assertThat(waypoint.getX()).isEqualTo(400);
    assertThat(waypoint.getY()).isEqualTo(300);
    assertThat(waypoint.getName()).isNull();
  }

  @Test
  void aNamedPointKeepsItsOwnCoordinates() {
    Waypoint waypoint = new Waypoint();
    waypoint.setName("Eichenkreuz");
    waypoint.setX(60);
    waypoint.setY(70);

    assertThat(waypoint.getLocation()).isNull();
    assertThat(waypoint.getX()).isEqualTo(60);
    assertThat(waypoint.getY()).isEqualTo(70);
    assertThat(waypoint.toString()).contains("name=Eichenkreuz", "x=60", "y=70");
  }

  @Test
  void aPointCarriesHowItWasReached() {
    Waypoint waypoint = new Waypoint();
    waypoint.setTravel("river,sea");

    assertThat(waypoint.getTravel()).isEqualTo("river,sea");
    assertThat(waypoint.toString()).contains("travel=river,sea");
  }

  @Test
  void aPointWithoutPlaceOrCoordinatesHasNone() {
    Waypoint waypoint = new Waypoint();

    assertThat(waypoint.getX()).isNull();
    assertThat(waypoint.getY()).isNull();
  }
}
