package coach.zander.chronicler.cli.gen.xml;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.xml.bind.JAXBException;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Characterization tests for the live XML generation pipeline (the one actually wired up in {@link
 * XmlStaticSiteGeneratorApp}). These pin down current, observed behavior - including the two Phase
 * 0 bug fixes - using a small self-contained fixture instead of the private content repo, so the
 * test runs on the public engine repo alone.
 */
class XmlStaticSiteGeneratorCharacterizationTest {

  private static final String FIXTURE_ROOT = "src/test/resources/fixture";

  @TempDir Path destinationDir;

  @TempDir Path dataDir;

  private String destination;

  @BeforeEach
  void setupDataDirOutsideTheRepo() throws IOException {
    // Copying the xml-data fixture into a temp dir (away from the project's working directory)
    // is what actually exercises the entity-resolution fix: it proves entities resolve relative
    // to the document's own location, not to whatever the process CWD happens to be.
    FileUtils.copyDirectory(new File(FIXTURE_ROOT, "xml-data"), dataDir.resolve("data").toFile());
    FileUtils.copyDirectory(new File(FIXTURE_ROOT, "img"), dataDir.resolve("img").toFile());
    destination = destinationDir.toString();
  }

  @Test
  void copiesStaticAssetsIntoTheDestination() throws IOException, JAXBException {
    runGenerator();

    assertTrue(
        new File(destination, "css/style.css").isFile(), "css was not copied into the destination");
    assertTrue(
        new File(destination, "js/script.js").isFile(), "js was not copied into the destination");
    assertTrue(
        new File(destination, "index.html").isFile(),
        "index.html was not copied into the destination");
    assertTrue(
        new File(destination, "notfound.html").isFile(),
        "notfound.html was not copied into the destination");
  }

  @Test
  void copiesImagesIntoTheDestinationWhenRequested() throws IOException, JAXBException {
    runGenerator();

    assertTrue(
        new File(destination, "img/platzhalter.txt").isFile(),
        "images were not copied into the destination");
  }

  @Test
  void loadsDataXmlWithEntitiesThatLiveNextToTheDocumentRatherThanInTheWorkingDirectory()
      throws IOException, JAXBException {
    // If this regresses to CWD-relative entity resolution, this assertion - and everything
    // downstream of it - simply won't find the generated pages, because the xml-data fixture
    // lives in a JUnit temp dir, never in the project's working directory.
    runGenerator();

    assertTrue(
        new File(destination, "html/home.html").isFile(),
        "data.xml's entities did not resolve, so the home page was never generated");
  }

  @Test
  void generatesOnePageForEachEntityType() throws IOException, JAXBException {
    runGenerator();

    assertTrue(new File(destination, "html/home.html").isFile());
    assertTrue(new File(destination, "html/idx.html").isFile());
    assertTrue(new File(destination, "html/chronicles.html").isFile());
    assertTrue(new File(destination, "html/map.html").isFile());
    assertTrue(new File(destination, "html/endeavor_Der_verlorene_Zehnt.html").isFile());
    assertTrue(new File(destination, "html/member_Alrik_Rabenstein.html").isFile());
    assertTrue(new File(destination, "html/stakeholder_Bosper_der_Fuhrmann.html").isFile());
    assertTrue(new File(destination, "html/creature_Furtnix.html").isFile());
    assertTrue(new File(destination, "html/location_Graufurt.html").isFile());
  }

  @Test
  void refusesAWaypointOutsideAnEvent() throws IOException {
    breakData("endeavor.xml", "</endeavor>", "<waypoint x=\"1\" y=\"1\"/></endeavor>");

    assertThatThrownBy(this::runGenerator)
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("does not match the engine's schema")
        .hasMessageContaining("endeavor.xml:")
        .hasMessageContaining("waypoint");
  }

  @Test
  void refusesAnAttributeTheEngineDoesNotKnow() throws IOException {
    breakData("locations.xml", "name=\"Graufurt\"", "name=\"Graufurt\" hide=\"1\"");

    assertThatThrownBy(this::runGenerator)
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("locations.xml:")
        .hasMessageContaining("hide");
  }

  @Test
  void refusesAWayOfTravelTheEngineDoesNotKnow() throws IOException {
    breakData(
        "endeavor-nebelmoor.xml",
        "<waypoint location=\"Turm im Nebelmoor\" travel=\"river\"/>",
        "<waypoint location=\"Turm im Nebelmoor\" travel=\"air\"/>");

    assertThatThrownBy(this::runGenerator)
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("endeavor-nebelmoor.xml:")
        .hasMessageContaining("air");
  }

  @Test
  void acceptsTravelAcrossCountry() throws IOException, JAXBException {
    breakData(
        "endeavor-nebelmoor.xml",
        "<waypoint location=\"Turm im Nebelmoor\" travel=\"river\"/>",
        "<waypoint location=\"Turm im Nebelmoor\" travel=\"cross\"/>");

    runGenerator();
  }

  @Test
  void refusesANameThatNoListKnows() throws IOException {
    breakData("endeavor.xml", "<creature>Furtnix</creature>", "<creature>Furtnixx</creature>");

    assertThatThrownBy(this::runGenerator)
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Furtnixx");
  }

  @Test
  void refusesAConfigurationWithoutCalendar() throws IOException {
    Path config = dataDir.resolve("data/chronicler.xml");
    String xml = Files.readString(config, StandardCharsets.UTF_8);
    Files.writeString(
        config, xml.replaceAll("(?s)<calendar.*</calendar>", ""), StandardCharsets.UTF_8);

    assertThatThrownBy(this::runGenerator)
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("chronicler.xml does not match the engine's schema")
        .hasMessageContaining("calendar");
  }

  @Test
  void givesAMapRouteToTheEndeavorEvenWhenAnEventCarriesItsTitle()
      throws IOException, JAXBException {
    breakData(
        "endeavor.xml",
        "<title>Hinterhalt an der Furt</title>",
        "<title>Der verlorene Zehnt</title>");

    runGenerator();

    assertThat(Files.readString(Path.of(destination, "html/endeavor_Der_verlorene_Zehnt.html")))
        .contains("data-miles=\"1.235 Meilen\"");
  }

  @Test
  void refusesAMapRouteForAnEndeavorNoListKnows() throws IOException {
    breakData("map.xml", "endeavor=\"Der verlorene Zehnt\"", "endeavor=\"Der verlorene Zehn\"");

    assertThatThrownBy(this::runGenerator)
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Der verlorene Zehn");
  }

  @Test
  void refusesAMapLineThatIsNotPoints() throws IOException {
    breakData("map.xml", "75.5,82", "75.5;82");

    assertThatThrownBy(this::runGenerator)
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("map.xml:");
  }

  @Test
  void refusesAnEnabledMapWithoutMaxZoom() throws IOException {
    breakData("chronicler.xml", " maxZoom=\"2\"", "");

    assertThatThrownBy(this::runGenerator)
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("maxZoom");
  }

  private void breakData(String file, String from, String to) throws IOException {
    Path path = dataDir.resolve("data/" + file);
    String xml = Files.readString(path, StandardCharsets.UTF_8);
    assertTrue(xml.contains(from), from);
    Files.writeString(path, xml.replace(from, to), StandardCharsets.UTF_8);
  }

  private void runGenerator() throws IOException, JAXBException {
    XmlStaticSiteGenerator generator = new XmlStaticSiteGenerator();
    generator.run(FIXTURE_ROOT + "/static", dataDir.toString(), destination, false, true, false);
  }
}
