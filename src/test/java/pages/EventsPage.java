package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.LocatorAssertions;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class EventsPage {
    Page page;
    private static final String navEvents = "#nav-events";
    private static final String eventCard = "event-card";
    private static final String seat = "seat";
    private static final String bookNowBtn = "book-now-btn";
    private Locator eventCards;
    private Locator targetCard;


    public EventsPage(Page page) {
        this.page = page;
    }

    public void goToEventsPage() {
        //setting timeout for specific locator action
        //page.locator("#nav-events").click(new Locator.ClickOptions().setTimeout(120000));
        page.locator(navEvents).click();
    }

    public void waitForEventsToLoad() {
        //Locator locators = page.locator("#event-card");

        //if devs have added data-testid then can use getByTestId data-testid value can be same as id
        eventCards = page.getByTestId(eventCard);
        assertThat(eventCards.first()).isVisible();
    }

    public void findEventCard(String titleCard) {
        System.out.println("eventCards " + eventCards);
        // Exact title match, so "Playwright Demo" does not also match "Playwright Demo 1"
        targetCard = eventCards.filter(new Locator.FilterOptions()
                .setHas(page.getByText(titleCard, new Page.GetByTextOptions().setExact(true))));

        // Actions - like wait, click, etc  default wait is for 30 secs
        // assertThat - assertion by default wait for 5 secs to change wait time globally
        // use PlaywrightAssertions.setDefaultAssertionTimeout for specific element
        // use new LocatorAssertions.IsVisibleOptions().setTimeout()
        // assertThat(targetCard).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(10000));
        assertThat(targetCard).isVisible();
    }

    public int getSeatsCount() {
        String seatsText = targetCard.getByText(seat).innerText();
        System.out.println("Seats text is " + seatsText);
        int seatCount = Integer.parseInt((seatsText.split("seats available")[0]).trim());
        return seatCount;
    }

    // The site is slow to update seat counts, so reload the Events page until the
    // count drops below the given number, trying up to 10 times about a second apart.
    public int waitForSeatsCountBelow(String titleCard, int seatsBefore) {
        int seats = seatsBefore;
        for (int attempt = 0; attempt < 10 && seats >= seatsBefore; attempt++) {
            if (attempt == 0) {
                goToEventsPage();
            } else {
                page.waitForTimeout(1000);
                page.reload();
            }
            // The site can be slow after a reload, so allow longer than the default 5s
            eventCards = page.getByTestId(eventCard);
            assertThat(eventCards.first()).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(15000));
            findEventCard(titleCard);
            seats = getSeatsCount();
        }
        return seats;
    }

    public void proceedToBooking() {
        targetCard.getByTestId(bookNowBtn).click();
    }
}
