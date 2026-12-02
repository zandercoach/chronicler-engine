package coach.zander.chronicler.links;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class InternalReferenceTaggerTest {

  private final InternalReferenceTagger tagger =
      new InternalReferenceTagger(
          List.of("Hal", "Ork", "Borbarad", "Borbarad-Moskito", "Punin", "Mühlbach"));

  @Test
  void linksAWholeWord() {
    assertThat(tagger.tag("Sie treffen Hal am Tor.")).isEqualTo("Sie treffen [[Hal]] am Tor.");
  }

  @Test
  void keepsAnInflectionEndingOutsideTheLink() {
    assertThat(tagger.tag("Die Orks fliehen vor Borbarads Schatten."))
        .isEqualTo("Die [[Ork]]s fliehen vor [[Borbarad]]s Schatten.");
  }

  @Test
  void keepsPluralAndInhabitantEndingsOutsideTheLink() {
    InternalReferenceTagger places = new InternalReferenceTagger(List.of("Thorwal", "Zant"));
    assertThat(places.tag("Eine Thorwalerin und drei Zantim."))
        .isEqualTo("Eine [[Thorwal]]erin und drei [[Zant]]im.");
  }

  @Test
  void leavesLongerWordsAlone() {
    assertThat(tagger.tag("Halt in der Halle, ein Orkan, die Borbaradianer."))
        .isEqualTo("Halt in der Halle, ein Orkan, die Borbaradianer.");
  }

  @Test
  void prefersTheLongerName() {
    assertThat(tagger.tag("Ein Borbarad-Moskito sticht."))
        .isEqualTo("Ein [[Borbarad-Moskito]] sticht.");
  }

  @Test
  void findsNamesAfterLineBreaksQuotesAndAtTheStart() {
    assertThat(tagger.tag("Hal ruft:\nBorbarad! „Punin“ (Mühlbach)"))
        .isEqualTo("[[Hal]] ruft:\n[[Borbarad]]! „[[Punin]]“ ([[Mühlbach]])");
  }

  @Test
  void leavesThePagesOwnNameAsText() {
    InternalReferenceTagger people =
        new InternalReferenceTagger(List.of("Mirela vom Mühlbach", "Mühlbach", "Hal"));
    assertThat(people.tag("Mirela vom Mühlbach kennt Hal.", "Mirela vom Mühlbach"))
        .isEqualTo("Mirela vom Mühlbach kennt [[Hal]].");
  }

  @Test
  void leavesExistingLinksAlone() {
    assertThat(tagger.tag("an der [[Akademie_Punin|Akademie zu Punin]] in Punin"))
        .isEqualTo("an der [[Akademie_Punin|Akademie zu Punin]] in [[Punin]]");
  }

  @Test
  void leavesTextAloneWithoutNames() {
    InternalReferenceTagger none = new InternalReferenceTagger(List.of());
    assertThat(none.tag("Hal")).isEqualTo("Hal");
    assertThat(tagger.tag("")).isEmpty();
    assertThat(tagger.tag(null)).isNull();
  }
}
