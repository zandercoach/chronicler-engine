package coach.zander.chronicler.beans;

import coach.zander.chronicler.model.ChronicleDate;
import coach.zander.chronicler.model.Endeavor;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MapBean extends ChroniclerPageBean {
  private String map;

  private List<Endeavor> endeavors;

  @Override
  public boolean isMapShown() {
    return true;
  }

  public List<Endeavor> getEndeavors() {
    return endeavors;
  }

  /**
   * The endeavors oldest first, so the map draws the newest on top and in the strongest colour. An
   * endeavor without a date of its own counts from its first event; one without any date comes
   * first.
   */
  public List<Endeavor> getEndeavorsByAge() {
    List<Endeavor> byAge = new ArrayList<Endeavor>(endeavors);
    byAge.sort(
        Comparator.comparing(MapBean::dateOf, Comparator.nullsFirst(Comparator.naturalOrder())));
    return byAge;
  }

  private static ChronicleDate dateOf(Endeavor endeavor) {
    if (endeavor.getDate() != null || endeavor.getEvents().isEmpty()) {
      return endeavor.getDate();
    }
    return endeavor.getEvents().get(0).getDate();
  }

  public String getMap() {
    return map;
  }

  /** All endeavors' lengths added up, or null when none has one. */
  public String getTotalMiles() {
    BigDecimal total = null;
    for (Endeavor endeavor : endeavors) {
      if (endeavor.getMiles() != null) {
        total = total == null ? endeavor.getMiles() : total.add(endeavor.getMiles());
      }
    }
    return Miles.format(total);
  }

  /** How many endeavors have a length. */
  public int getMeasuredCount() {
    int count = 0;
    for (Endeavor endeavor : endeavors) {
      if (endeavor.getMiles() != null) {
        count++;
      }
    }
    return count;
  }

  public void setEndeavors(List<Endeavor> endeavors) {
    this.endeavors = endeavors;
  }

  public void setMap(String map) {
    this.map = map;
  }
}
