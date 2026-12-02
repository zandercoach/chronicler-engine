package coach.zander.chronicler.beans;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

/** Lengths as the pages show them: whole miles, German grouping. */
final class Miles {

  private Miles() {}

  /** "1.235 Meilen", or null for no length. */
  static String format(BigDecimal miles) {
    if (miles == null) {
      return null;
    }
    NumberFormat format = NumberFormat.getIntegerInstance(Locale.GERMANY);
    return format.format(miles.setScale(0, RoundingMode.HALF_UP)) + " Meilen";
  }
}
