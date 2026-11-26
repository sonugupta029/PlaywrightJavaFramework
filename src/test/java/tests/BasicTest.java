package tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.nio.file.Paths;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class BasicTest {

    Page page;
    BrowserContext context;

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

        // Step 1 - Create event from Admin page
        page.navigate("https://eventhub.rahulshettyacademy.com/admin/events");

        //if id is there then CSS is #id
        //if classname is there then CSS is .<classname> e.g .booking-ref
        //last option if none of the built in locator work but here we have option of
        // using getByLabel as well as getByPlaceholder
        page.locator("#event-title-input").fill("Playwright Demo");

        //we can use getByPlaceholder as well for below
        // how to get css for child element if no built in locator works. Find the parent of element in this case
        // admin-event-form and then write the tag name of child element in this case textarea
        page.locator("#admin-event-form textarea").fill("Demo of Playwright");

        page.getByLabel("Category").selectOption("Workshop");
        page.getByLabel("City").fill("Bokaro");
        page.getByLabel("Venue").fill("Chas");

        //inspect and use format 2026-10-29T10:00, T is space
        page.getByLabel("Event Date & Time").fill("2026-10-30T10:00");
        page.getByLabel("Price ($)").fill("101");
        page.getByLabel("Total Seats").fill("100");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("+ Add Event")).click();

        // use getByText if you don't care where the text is like a toast message
        page.getByText("Event Created!").isVisible();

        // Step 2 - Find newly created event  in the events page

        //setting timeout for specific locator action
        //page.locator("#nav-events").click(new Locator.ClickOptions().setTimeout(120000));
        page.locator("#nav-events").click();

        //Locator locators = page.locator("#event-card");

        //if devs have added data-testid then can use getByTestId data-testid value can be same as id
        Locator eventCards = page.getByTestId("event-card");
        System.out.println("eventCards " + eventCards);
        Locator targetCard = eventCards.filter(new Locator.FilterOptions().setHasText("Playwright Demo"));

        // Actions - like wait, click, etc  default wait is for 30 secs
        // assertThat - assertion by default wait for 5 secs to change wait time globally
        // use PlaywrightAssertions.setDefaultAssertionTimeout for specific element
        // use new LocatorAssertions.IsVisibleOptions().setTimeout()
        // assertThat(targetCard).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(10000));
        assertThat(targetCard).isVisible();

        String seatsText = targetCard.getByText("seat").innerText();
        System.out.println("Seats text is " + seatsText);
        int seatCount = Integer.parseInt((seatsText.split("seats available")[0]).trim());
        targetCard.getByTestId("book-now-btn").click();

        // Book the ticket for event

        page.getByLabel("Full Name").fill("Test");
        page.getByLabel("Email").fill("test001@mailinator.com");
        page.getByLabel("Phone Number").fill("+911234567890");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Confirm Booking")).click();

        //Confirm Booking
        assertThat(page.getByText("Your tickets are reserved.")).isVisible();

        String bookingRef = page.locator(".booking-ref").innerText();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("View My Bookings")).click();
        assertThat(page.getByText("View and manage all your ticket bookings")).isVisible();

        //Verify in Booking History

        Locator bookingCards = page.getByTestId("booking-card");
        System.out.println("bookingCards " + bookingCards);

        Locator targetBookingCard = bookingCards.filter(new Locator.FilterOptions().setHasText(bookingRef));
        assertThat(targetBookingCard).isVisible();

        //seat count reduction check
        page.locator("#nav-events").click();
        page.waitForTimeout(1000); //website has slow servers and takes time to reflect updated data

        Locator eventCardsAfterBooking = page.getByTestId("event-card");
        System.out.println("eventCards " + eventCardsAfterBooking);
        Locator targetCardAfterBooking = eventCards.filter(new Locator.FilterOptions().setHasText("Playwright Demo"));
        String seatsCountTextAfterBooking = targetCardAfterBooking.getByText("seats").innerText();
        System.out.println("Seats count text after booking is " + seatsCountTextAfterBooking);

        int seatCountAfterBooking = Integer.parseInt((seatsCountTextAfterBooking.split("seats available")[0]).trim());

        Assert.assertTrue(seatCountAfterBooking < seatCount, "Seat count is reduced. Seat count before booking " + seatCount + "Seat count after booking " + seatCountAfterBooking);
    }

    @AfterMethod
    public void tearDown(){
        // Stop tracing and export it into a zip archive.
        context.tracing().stop(new Tracing.StopOptions()
                .setPath(Paths.get("trace.zip")));
    }
}
