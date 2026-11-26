package pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import java.net.URI;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class AdminEventsPage {

    Page page;
    String baseURL;
    private static final String EVENT_TITLE = "#event-title-input";
    private static final String ADMIN_EVENT_FORM = "#admin-event-form textarea";
    private static final String CATEGORY = "Category";
    private static final String CITY = "City";
    private static final String VENUE = "Venue";
    private static final String EVENT_DATE_TIME = "Event Date & Time";
    private static final String PRICE = "Price ($)";
    private static final String TOTAL_SEATS = "Total Seats";
    private static final String SUCCESS_TOAST = "Event Created!";


    public AdminEventsPage(Page page, String baseURL){
        this.page = page;
        this.baseURL = baseURL;
    }

    public void goToEventsPage(){
        // Same host as baseURL (e.g. .../login -> .../admin/events), so it follows the chosen env
        page.navigate(URI.create(baseURL).resolve("/admin/events").toString());
    }

    public void createEvent(String title, String description, String category, String city,
                            String venue, String eventDateTime, String price, String totalSeats){
        //if id is there then CSS is #id
        //if classname is there then CSS is .<classname> e.g .booking-ref
        //last option if none of the built in locator work but here we have option of
        // using getByLabel as well as getByPlaceholder
        page.locator(EVENT_TITLE).fill(title);

        //we can use getByPlaceholder as well for below
        // how to get css for child element if no built in locator works. Find the parent of element in this case
        // admin-event-form and then write the tag name of child element in this case textarea
        page.locator(ADMIN_EVENT_FORM).fill(description);

        page.getByLabel(CATEGORY).selectOption(category);
        page.getByLabel(CITY).fill(city);
        page.getByLabel(VENUE).fill(venue);

        //inspect and use format 2026-10-29T10:00, T is space
        page.getByLabel(EVENT_DATE_TIME).fill(eventDateTime);
        page.getByLabel(PRICE).fill(price);
        page.getByLabel(TOTAL_SEATS).fill(totalSeats);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("+ Add Event")).click();

        // use getByText if you don't care where the text is like a toast message
        assertThat(page.getByText(SUCCESS_TOAST)).isVisible();
    }
}
