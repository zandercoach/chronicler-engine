package coach.zander.chronicler.beans;

import coach.zander.chronicler.model.Endeavor;
import coach.zander.chronicler.model.Member;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Lengths as the pages show them: whole miles, German grouping. */
final class Miles {

  private Miles() {}

  /** "1.235 Meilen", or null for no length. */
  static String format(BigDecimal miles) {
    if (miles == null) {
      return null;
    }
    NumberFormat format = NumberFormat.getIntegerInstance(Locale.GERMANY);
    return format.format(round(miles)) + " Meilen";
  }

  /**
   * An endeavor's lengths: one, without names, when every member travelled the same; otherwise one
   * line per length with those who travelled it, longest first. Members who travelled no measured
   * way are left out. Empty when the endeavor has no lengths.
   */
  static List<String> byMember(Endeavor endeavor) {
    Map<BigDecimal, List<String>> names = new LinkedHashMap<BigDecimal, List<String>>();
    int travelled = 0;
    for (Member member : endeavor.getMembers()) {
      BigDecimal miles = endeavor.getMiles(member);
      if (miles != null) {
        names.computeIfAbsent(round(miles), m -> new ArrayList<String>()).add(member.getName());
        travelled++;
      }
    }
    List<String> lines = new ArrayList<String>();
    if (names.size() == 1 && travelled == endeavor.getMembers().size()) {
      lines.add(format(names.keySet().iterator().next()));
      return lines;
    }
    List<BigDecimal> lengths = new ArrayList<BigDecimal>(names.keySet());
    lengths.sort(Comparator.reverseOrder());
    for (BigDecimal miles : lengths) {
      lines.add(String.join(", ", names.get(miles)) + ": " + format(miles));
    }
    return lines;
  }

  /** How far a member travelled in all the given endeavors, or null when in none of them. */
  static BigDecimal total(Member member, List<Endeavor> endeavors) {
    BigDecimal total = null;
    for (Endeavor endeavor : endeavors) {
      BigDecimal miles = endeavor.getMiles(member);
      if (miles != null) {
        total = total == null ? miles : total.add(miles);
      }
    }
    return total;
  }

  private static BigDecimal round(BigDecimal miles) {
    return miles.setScale(0, RoundingMode.HALF_UP);
  }
}
