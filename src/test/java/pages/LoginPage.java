package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class LoginPage {

    Page page;
    String baseURL;
    private static final String emailPlaceHolder = "you@email.com";
    private static final String passwordLabel = "Password";

    public LoginPage(Page page, String baseURL) {
        this.page = page;
        this.baseURL = baseURL;
    }

    public void login() {
        page.navigate(baseURL);

        String pageTitle = page.title();
        System.out.println("Page title is " + pageTitle);
        assertThat(page).hasTitle("EventHub — Discover & Book Events");

        //overriding global timeout only for this locator
        page.getByPlaceholder(emailPlaceHolder).fill("sonu.gupta@mailinator.com", new Locator.FillOptions().setTimeout(10000)); //checking diff types of locators

        page.getByLabel(passwordLabel).fill("Qwerty@05");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();
    }
}
