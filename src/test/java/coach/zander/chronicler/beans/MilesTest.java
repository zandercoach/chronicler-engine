package coach.zander.chronicler.beans;

import static org.assertj.core.api.Assertions.assertThat;

import coach.zander.chronicler.model.Endeavor;
import coach.zander.chronicler.model.MapData;
import coach.zander.chronicler.model.MapRoute;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class MilesTest {

  @Test
  void showsWholeMilesWithGermanGrouping() {
    assertThat(Miles.format(new BigDecimal("1234.5"))).isEqualTo("1.235 Meilen");
    assertThat(Miles.format(new BigDecimal("0.4"))).isEqualTo("0 Meilen");
    assertThat(Miles.format(null)).isNull();
  }

  @Test
  void theMapPageAddsUpTheEndeavorsThatHaveALength() {
    Endeavor measured = endeavorOf("364.64");
    Endeavor alsoMeasured = endeavorOf("10.36");
    MapBean bean = new MapBean();
    bean.setEndeavors(List.of(measured, new Endeavor(), alsoMeasured));

    assertThat(bean.getTotalMiles()).isEqualTo("375 Meilen");
    assertThat(bean.getMeasuredCount()).isEqualTo(2);
  }

  @Test
  void theMapPageHasNoTotalWithoutLengths() {
    MapBean bean = new MapBean();
    bean.setEndeavors(List.of(new Endeavor()));

    assertThat(bean.getTotalMiles()).isNull();
    assertThat(bean.getMeasuredCount()).isZero();
  }

  private static Endeavor endeavorOf(String miles) {
    Endeavor endeavor = new Endeavor();
    MapRoute route = new MapRoute();
    route.setEndeavor(endeavor);
    route.setMiles(new BigDecimal(miles));
    MapData map = new MapData();
    map.getRoutes().add(route);
    map.apply();
    return endeavor;
  }
}
