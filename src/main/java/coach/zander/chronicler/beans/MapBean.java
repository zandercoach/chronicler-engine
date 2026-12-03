package coach.zander.chronicler.beans;

import coach.zander.chronicler.model.ChronicleDate;
import coach.zander.chronicler.model.Endeavor;
import coach.zander.chronicler.model.Member;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;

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

  /** Every member who travelled a measured way, the farthest first. */
  public List<Member> getTravellers() {
    SortedSet<Member> members = new TreeSet<Member>();
    for (Endeavor endeavor : endeavors) {
      members.addAll(endeavor.getMembers());
    }
    List<Member> travellers = new ArrayList<Member>();
    for (Member member : members) {
      if (Miles.total(member, endeavors) != null) {
        travellers.add(member);
      }
    }
    travellers.sort(
        Comparator.comparing((Member member) -> Miles.total(member, endeavors)).reversed());
    return travellers;
  }

  /** How far a member travelled in all endeavors, e.g. "1.235 Meilen", or null. */
  public String miles(Member member) {
    return Miles.format(Miles.total(member, endeavors));
  }

  /** How many endeavors have lengths. */
  public int getMeasuredCount() {
    int count = 0;
    for (Endeavor endeavor : endeavors) {
      if (endeavor.isMeasured()) {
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
