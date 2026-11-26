package tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;


import java.nio.file.Paths;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class MockWebTest {

    Page page;
    BrowserContext context;
    Locator eventCards;

    @BeforeMethod
    public void setUp() {
        Playwright playwright = Playwright.create();
        Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
//        page = browser.newPage();
        context = browser.newContext();
        page = context.newPage();
        context.tracing().start(new Tracing.StartOptions()
                .setScreenshots(true)
                .setSnapshots(true)
                .setSources(true));
        page.navigate("https://eventhub.rahulshettyacademy.com/login");
//        page.setDefaultTimeout(8000); //Global locator actions timeout 8 seconds
//        PlaywrightAssertions.setDefaultAssertionTimeout(7000); //Global assertion timeout 7 seconds

    }

    @Test
    public void DemoTest() {
//        Browser browser = playwright.webkit().launch();//safari
//        Browser browser = playwright.firefox().launch();
//        Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setChannel("chrome")
//                .setHeadless(false)); // channel for browser specify

        String pageTitle = page.title();
        System.out.println("Page title is " + pageTitle);
        assertThat(page).hasTitle("EventHub — Discover & Book Events");
//        page.getByLabel("Email").fill("sonu.gupta@mailinator.com");

        //overriding global timeout only for this locator
        page.getByPlaceholder("you@email.com").fill("sonu.gupta@mailinator.com", new Locator.FillOptions().setTimeout(10000)); //checking diff types of locators

        page.getByLabel("Password").fill("Qwerty@05");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();
        Locator homePage = page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Browse Events →"));
        System.out.println("Home page is " + homePage.textContent());
        assertThat(homePage).isVisible();

        //Add listener before to mock
        page.route("**/api/events**", route -> route.fulfill(new Route.FulfillOptions()
                .setPath(Paths.get("src/test/resources/events_6.json"))));

        // Check banner is displayed by mocking API
        page.navigate("https://eventhub.rahulshettyacademy.com/events");
        eventCards = page.getByTestId("event-card");
        assertThat(eventCards.first()).isVisible(); //sometimes takes time to load so wait for 1st card to load
        Assert.assertEquals(eventCards.count(), 6);
        Assert.assertTrue(page.locator(".mx-1").first().isVisible());
    }

    //keep separate mocking in separate test as a best practise
    @Test
    public void routeResumeTest() {

        String pageTitle = page.title();
        System.out.println("Page title is " + pageTitle);
        assertThat(page).hasTitle("EventHub — Discover & Book Events");
       page.getByLabel("Email").fill("sonu.gupta@mailinator.com");

        //overriding global timeout only for this locator
        page.getByPlaceholder("you@email.com").fill("sonu.gupta@mailinator.com", new Locator.FillOptions().setTimeout(10000)); //checking diff types of locators

        page.getByLabel("Password").fill("Qwerty@05");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();
        Locator homePage = page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Browse Events →"));
        System.out.println("Home page is " + homePage.textContent());
        assertThat(homePage).isVisible();

        page.getByTestId("nav-bookings").click();
        page.route("**/api/bookings/**", route -> route.resume(new Route.ResumeOptions().setUrl("https://eventhub.rahulshettyacademy.com/bookings/49413")));

        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("View Details")).first().click();

        assertThat(page.getByText("Booking not found")).isVisible(); //should be AccessDenied but web app has a bug
    }

}