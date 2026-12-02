package coach.zander.chronicler.model;

/** A link to another map: where it goes and, if the instance names it, its text. */
public final class MapLink {

  private final String href;
  private final String text;

  public MapLink(String href, String text) {
    this.href = href;
    this.text = text;
  }

  public String getHref() {
    return href;
  }

  /** The link's text, or null when the instance gives none. */
  public String getText() {
    return text;
  }
}
