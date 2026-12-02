package coach.zander.chronicler.beans;

import coach.zander.chronicler.model.Endeavor;
import java.math.BigDecimal;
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
