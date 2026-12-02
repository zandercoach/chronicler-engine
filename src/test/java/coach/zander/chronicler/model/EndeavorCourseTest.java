package coach.zander.chronicler.model;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import java.io.StringReader;
import java.util.List;
import javax.xml.transform.stream.StreamSource;
import org.junit.jupiter.api.Test;

class EndeavorCourseTest {

  private static Endeavor read(String xml) throws JAXBException {
    return JAXBContext.newInstance(Endeavor.class)
        .createUnmarshaller()
        .unmarshal(new StreamSource(new StringReader(xml)), Endeavor.class)
        .getValue();
  }

  @Test
  void theRouteIsTheWaysOfTheEventsInOrder() throws JAXBException {
    Endeavor endeavor =
        read(
            """
            <endeavor>
              <title>Reise</title>
              <event><title>Aufbruch</title><waypoint x="1" y="1"/><waypoint x="2" y="2"/></event>
              <event><title>Rast</title></event>
              <event><title>Ankunft</title><waypoint x="3" y="3"/></event>
            </endeavor>
            """);

    assertThat(endeavor.getWaypoints()).extracting(Waypoint::getX).containsExactly(1, 2, 3);
    assertThat(endeavor.getWaypointsOutsideEvents()).isEmpty();
  }

  @Test
  void aWaypointKnowsItsEventAndEndeavor() throws JAXBException {
    Endeavor endeavor =
        read(
            """
            <endeavor>
              <title>Reise</title>
              <event><title>Aufbruch</title><waypoint x="2" y="2"/></event>
            </endeavor>
            """);

    Waypoint waypoint = endeavor.getWaypoints().get(0);
    assertThat(waypoint.getEvent().getTitle()).isEqualTo("Aufbruch");
    assertThat(waypoint.getEndeavor()).isSameAs(endeavor);
  }

  @Test
  void aWaypointOutsideAnEventIsReadNotDropped() throws JAXBException {
    Endeavor endeavor =
        read(
            """
            <endeavor>
              <title>Reise</title>
              <event><title>Aufbruch</title></event>
              <waypoint x="4" y="4"/>
            </endeavor>
            """);

    assertThat(endeavor.getWaypointsOutsideEvents()).hasSize(1);
    assertThat(endeavor.getWaypoints()).isEmpty();
  }

  @Test
  void eventsCanBeSetInCode() {
    Endeavor endeavor = new Endeavor();
    endeavor.add(new Event());
    endeavor.setEvents(List.of(new Event(), new Event()));

    assertThat(endeavor.getEvents()).hasSize(2);
    assertThat(new Waypoint().getTravellers()).isEmpty();
  }
}
