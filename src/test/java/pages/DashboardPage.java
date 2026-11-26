package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PageAssertions;
import com.microsoft.playwright.options.AriaRole;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class DashboardPage {
    Page page;

    public DashboardPage(Page page){
        this.page = page;
    }

    public void waitForEventsToLoad(){
        Locator homePage = page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Browse Events →"));
        System.out.println("Home page is " + homePage.textContent());
        assertThat(homePage).isVisible();
    }
}
