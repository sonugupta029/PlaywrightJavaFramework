package tests;

import com.jayway.jsonpath.JsonPath;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;
import org.testng.Assert;
import org.testng.annotations.Test;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.util.HashMap;
import java.util.List;

public class APITesting {

    @Test
    public void e2eAPITest(){
        Playwright playwright = Playwright.create();
        APIRequestContext apiRequestContext = playwright.request().newContext();

        //Login
        HashMap<Object, Object> loginPayload = new HashMap<>();
        loginPayload.put("email", "sonu.gupta@mailinator.com");
        loginPayload.put("password", "Qwerty@05");
        APIResponse loginResponse = apiRequestContext.post("https://api.eventhub.rahulshettyacademy.com/api/auth/login",
                RequestOptions.create().setData(loginPayload));
        Assert.assertTrue(loginResponse.ok(), "Login success");
        System.out.println("Login API response is "+loginResponse.text());

        String token = JsonPath.read(loginResponse.text(), "$.token");
        System.out.println("Token is "+token);

        //Create Event

        HashMap<Object, Object> createEventPayload = new HashMap<>();
        createEventPayload.put("title", "API Testing Demo Playwright");
        createEventPayload.put("description", "API Testing");
        createEventPayload.put("category", "Concert");
        createEventPayload.put("venue", "Domlur");
        createEventPayload.put("city", "Bangalore");
        createEventPayload.put("eventDate", "2026-12-17T09:05:00.000Z");
        createEventPayload.put("price", 100);
        createEventPayload.put("totalSeats", 100);


        APIResponse createEventResponse = apiRequestContext.post("https://api.eventhub.rahulshettyacademy.com/api/events",
                RequestOptions.create().setHeader("Authorization", "Bearer "+token)
                        .setData(createEventPayload));

        Assert.assertTrue(createEventResponse.ok(), "Create Event API should succeed");
        System.out.println("Create Event API response is "+createEventResponse.text());

        Integer eventId = JsonPath.read(createEventResponse.text(), "$.data.id");
        System.out.println("ID is "+eventId);

        //Get Event

        APIResponse getEventResponse = apiRequestContext.get("https://api.eventhub.rahulshettyacademy.com/api/events?",
                RequestOptions.create().setHeader("Authorization", "Bearer "+token)
                        .setQueryParam("page", 1).setQueryParam("limit", 12));


        Assert.assertTrue(getEventResponse.ok(), "Get Event API should succeed");
        System.out.println(getEventResponse.text());
        List<Integer> allEventID = JsonPath.read(getEventResponse.text(), "$.data[*].id");
        Assert.assertTrue(allEventID.contains(eventId), "Created event id should appear in list");

        //Delete event

        APIResponse deleteAPIResponse = apiRequestContext.delete("https://api.eventhub.rahulshettyacademy.com/api/events/"+eventId,
                RequestOptions.create().setHeader("Authorization", "Bearer "+token));

        Assert.assertTrue(deleteAPIResponse.ok(), "Delete API should succeed");
        System.out.println("Delete API response is "+deleteAPIResponse.text());

        //Verify Deletion is success

        getEventResponse = apiRequestContext.get("https://api.eventhub.rahulshettyacademy.com/api/events?",
                RequestOptions.create().setHeader("Authorization", "Bearer "+token)
                        .setQueryParam("page", 1).setQueryParam("limit", 12));

        Assert.assertTrue(getEventResponse.ok(), "Get Event API should succeed");
        System.out.println(getEventResponse.text());
        List<Integer> allEventIDAfterDelete = JsonPath.read(getEventResponse.text(), "$.data[*].id");
        Assert.assertFalse(allEventIDAfterDelete.contains(eventId), "Created event id should not appear in list after delete");
        System.out.println("Deletion is successful");
    }
}
