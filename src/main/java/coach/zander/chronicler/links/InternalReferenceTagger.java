package coach.zander.chronicler.links;

import java.util.Collection;
import java.util.Comparator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Marks every mention of a known name in a text as an internal link ({@code [[Name]]}).
 *
 * <p>A name counts as mentioned when it stands as a word of its own: no letter or digit right
 * before it, and after it either the end of the word or an ending (s, es, n, en, e for inflection;
 * er, ern, erin for plurals and inhabitants; im for Aventurian plurals), which stays outside the
 * link. Where two names start at the same place, the longer one wins. Text that already is a link
 * ({@code [[...]]}) is left alone, and so is the name of the page the text stands on: a page does
 * not link to itself.
 */
final class InternalReferenceTagger {
  private static final Pattern EXISTING_LINK = Pattern.compile("\\[\\[.*?]]", Pattern.DOTALL);
  private final Pattern mention;

  InternalReferenceTagger(Collection<String> names) {
    String alternatives =
        names.stream()
            .filter(name -> name != null && !name.isBlank())
            .distinct()
            .sorted(Comparator.comparingInt(String::length).reversed())
            .map(Pattern::quote)
            .collect(Collectors.joining("|"));
    mention =
        alternatives.isEmpty()
            ? null
            : Pattern.compile(
                "(?<![\\p{L}\\p{N}])("
                    + alternatives
                    + ")(?=(?:s|es|n|en|e|er|ern|erin|im)?(?![\\p{L}\\p{N}]))");
  }

  String tag(String text) {
    return tag(text, null);
  }

  String tag(String text, String ownName) {
    if (mention == null || text == null || text.isEmpty()) {
      return text;
    }
    StringBuilder result = new StringBuilder(text.length());
    Matcher link = EXISTING_LINK.matcher(text);
    int start = 0;
    while (link.find()) {
      tagPlainText(text.substring(start, link.start()), ownName, result);
      result.append(link.group());
      start = link.end();
    }
    tagPlainText(text.substring(start), ownName, result);
    return result.toString();
  }

  private void tagPlainText(String plain, String ownName, StringBuilder result) {
    Matcher matcher = mention.matcher(plain);
    while (matcher.find()) {
      String name = matcher.group(1);
      String replacement = name.equals(ownName) ? name : "[[" + name + "]]";
      matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
    }
    matcher.appendTail(result);
  }
}
