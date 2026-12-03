package coach.zander.chronicler.beans;

import coach.zander.chronicler.model.Creature;
import coach.zander.chronicler.model.Endeavor;
import coach.zander.chronicler.model.Location;
import coach.zander.chronicler.model.Member;
import coach.zander.chronicler.model.Stakeholder;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public class EndeavorBean extends ChroniclerPageBean {
  private Endeavor endeavor;

  @Override
  public String getSubject() {
    return getEndeavor().getTitle();
  }

  /** An endeavor with a way to draw shows it on the map. */
  @Override
  public boolean isMapShown() {
    return !endeavor.getWays().isEmpty();
  }

  public Endeavor getEndeavor() {
    return endeavor;
  }

  public List<Member> getMembers() {
    return endeavor.getMembers();
  }

  public List<Creature> getCreatures() {
    return endeavor.getCreatures();
  }

  public List<Stakeholder> getStakeholders() {
    return endeavor.getStakeholders();
  }

  public List<Location> getLocations() {
    return endeavor.getLocations();
  }

  public void setEndeavor(Endeavor endeavor) {
    Objects.requireNonNull(endeavor, "endeavor must not be null");
    this.endeavor = endeavor;
    this.setPageTitle(endeavor.getClass().getSimpleName() + " - " + endeavor.getTitle());
  }
}
