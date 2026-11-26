package tests;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.*;
import utils.DataProviderUtil;

import java.io.IOException;
import java.util.Map;

public class FrameworkBuildDataDrivenTest extends BaseTest {

    @DataProvider(name = "eventBookingData")
    public Object[][] eventBookingData() throws IOException {
        Object[][] jsonDataToMap = DataProviderUtil.getJsonDataToMap("/src/test/resources/eventBookingData.json");
        return jsonDataToMap;
    }

    @Test(dataProvider = "eventBookingData")
    public void DemoTest(Map<String, String> data) {


        LoginPage loginPage = new LoginPage(page, baseURL);
        loginPage.login();

        DashboardPage dashboardPage = new DashboardPage(page);
        dashboardPage.waitForEventsToLoad();

        AdminEventsPage adminEventsPage = new AdminEventsPage(page, baseURL);
        adminEventsPage.goToEventsPage();

        // Step 1 - Create event from Admin page
        // Unique title, so reruns don't find cards left over from earlier runs
        String eventTitle = data.get("titlePrefix") + " " + System.currentTimeMillis();
        adminEventsPage.createEvent(
                eventTitle,
                data.get("description"),
                data.get("category"),
                data.get("city"),
                data.get("venue"),
                data.get("dateTime"),
                data.get("price"),
                data.get("totalSeats")
        );

        // Step 2 - Find newly created event  in the events page
        EventsPage eventsPage = new EventsPage(page);
        eventsPage.goToEventsPage();
        eventsPage.waitForEventsToLoad();
        eventsPage.findEventCard(eventTitle);
        int seatsNumBeforeBooking = eventsPage.getSeatsCount();
        eventsPage.proceedToBooking();


        // Book the ticket for event
        BookingFormPage bookingFormPage = new BookingFormPage(page);
        bookingFormPage.fillAndConfirmBooking(data.get("fullName"), data.get("email"), data.get("phoneNumber"));

        // Step 3 - Seat count on the event card should go down after booking
        int seatsNumAfterBooking = eventsPage.waitForSeatsCountBelow(eventTitle, seatsNumBeforeBooking);
        Assert.assertTrue(seatsNumAfterBooking < seatsNumBeforeBooking,
                "Seats before booking: " + seatsNumBeforeBooking + ", after booking: " + seatsNumAfterBooking);

/*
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

        Assert.assertTrue(seatCountAfterBooking < seatCount, "Seat count is reduced. Seat count before booking " + seatCount + "Seat count after booking " + seatCountAfterBooking);*/
    }


}
