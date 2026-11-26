package tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class FrameworkBuildTest extends BaseTest{


    @Test
    public void DemoTest() {


        LoginPage loginPage = new LoginPage(page, baseURL);
        loginPage.login();

        DashboardPage dashboardPage = new DashboardPage(page);
        dashboardPage.waitForEventsToLoad();

        AdminEventsPage adminEventsPage = new AdminEventsPage(page, baseURL);
        adminEventsPage.goToEventsPage();

        // Step 1 - Create event from Admin page
        // Unique title, so reruns don't find cards left over from earlier runs
        String eventTitle = "Playwright Demo" + " " + System.currentTimeMillis();
        adminEventsPage.createEvent(
                eventTitle,
                "Demo of Playwright",
                "Workshop",
                "Bokaro",
                "Chas",
                "2027-10-30T10:00",
                "101",
                "100"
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
        bookingFormPage.fillAndConfirmBooking("Test", "test001@mailinator.com", "+911234567890");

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
