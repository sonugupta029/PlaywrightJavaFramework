package tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.nio.file.Paths;


public class MoreUIValidationTest {

    Page page;
    BrowserContext context;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        Playwright playwright = Playwright.create();
        Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));

        // Create a new incognito browser context.
        context = browser.newContext();
        page = context.newPage();

        // Start tracing before creating / navigating a page.
        context.tracing().start(new Tracing.StartOptions()
                .setScreenshots(true)
                .setSnapshots(true)
                .setSources(true));
        page.navigate("https://rahulshettyacademy.com/loginpagePractise/");

//        https://rahulshettyacademy.com/documents-request
//        Free Access to InterviewQues/ResumeAssistance/Material

    }

    @Test
    public void childWindowHandle(){

        //need to use lambda to tell playwright to listen(act as listener) that when I click on this new context will open, keep track of it
        Page newPage = context.waitForPage(()-> page.locator(".blinkingText").first().click());
        newPage.waitForLoadState(); //we did not use this earlier as navigate() has inbuilt waitForLoadState()
//        String childText = newPage.locator(".red").textContent();
        String childText = newPage.locator(".red").innerText();

        String emailFromChildPage = childText.split("at ")[1].split(" ")[0];
        System.out.println("Email from child page is "+emailFromChildPage);

        page.getByLabel("Username:").fill(emailFromChildPage);
        String emailEntered = page.getByLabel("Username:").inputValue();
        System.out.println("Email entered is "+emailEntered);

    }

    @Test(groups = {"smoke"})
    public void uiControls(){

        Locator userRadioBtn = page.getByRole(AriaRole.RADIO, new Page.GetByRoleOptions().setName("User"));
        userRadioBtn.click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Okay")).click();
        Assert.assertTrue(userRadioBtn.isChecked(), "User radio btn is checked");
        Locator termsCheckbox = page.getByRole(AriaRole.CHECKBOX, new Page.GetByRoleOptions().setName("I Agree to the terms and conditions"));
        termsCheckbox.click();
        Assert.assertTrue(termsCheckbox.isChecked(), "I Agree to the terms and conditions is checked");

        //since label is missing (page.getByLabel("Category").selectOption("Workshop");),
        // we are using combobox since there is only one drop down element, if multiple present then use css
        page.getByRole(AriaRole.COMBOBOX).selectOption("Teacher");

    }

    @AfterMethod
    public void tearDown(){
        // Stop tracing and export it into a zip archive.
        context.tracing().stop(new Tracing.StopOptions()
                .setPath(Paths.get("trace.zip")));
    }
}
