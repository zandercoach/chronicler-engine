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
