package coach.zander.chronicler.beans;

import coach.zander.chronicler.model.ChroniclerObject;
import coach.zander.chronicler.model.Endeavor;
import coach.zander.chronicler.model.Member;

public class MemberBean extends ChroniclerObjectBean {
  private Member member;

  public Member getMember() {
    return member;
  }

  @Override
  public ChroniclerObject getObject() {
    return getMember();
  }

  /** How far the member travelled in an endeavor, e.g. "1.235 Meilen", or null. */
  public String miles(Endeavor endeavor) {
    return Miles.format(endeavor.getMiles(member));
  }

  /** How far the member travelled in the whole chronicle, or null when nothing is measured. */
  public String getTotalMiles() {
    return Miles.format(Miles.total(member, member.getEndeavors()));
  }

  public void setMember(Member member) {
    this.member = member;
  }
}
