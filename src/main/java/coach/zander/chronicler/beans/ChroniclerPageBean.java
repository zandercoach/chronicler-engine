package coach.zander.chronicler.beans;

public abstract class ChroniclerPageBean {
  private NavigationBean navigation;
  private String pageTitle;

  public NavigationBean getNavigation() {
    return navigation;
  }

  /** The name of what this page is about, or null for pages about no single entry. */
  public String getSubject() {
    return null;
  }

  /** Whether this page draws a map, so it loads what drawing one takes. */
  public boolean isMapShown() {
    return false;
  }

  public String getPageTitle() {
    return pageTitle;
  }

  public void setNavigation(NavigationBean navigation) {
    this.navigation = navigation;
  }

  public void setPageTitle(String pageTitle) {
    this.pageTitle = pageTitle;
  }
}
