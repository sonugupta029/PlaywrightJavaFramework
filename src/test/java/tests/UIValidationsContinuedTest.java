package tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.nio.file.Paths;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;


public class UIValidationsContinuedTest {
    Page page;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        Playwright playwright = Playwright.create();
        Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        page = browser.newPage();
        page.navigate("https://rahulshettyacademy.com/AutomationPractice/");
    }

    @Test(groups = {"smoke"})
    public void popupValidations() {
        assertThat(page.getByPlaceholder("Hide/Show Example")).isVisible();
        page.locator("#hide-textbox").click();
        assertThat(page.getByPlaceholder("Hide/Show Example")).isHidden();
        //Dialog boxes in playwright or Pop up
        page.onDialog(dialog -> dialog.accept()); //Listener
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Alert")).click();

        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Mouse Hover")).hover();
//        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Top")).click();

        FrameLocator frameLocator = page.frameLocator("#courses-iframe");
        frameLocator.getByRole(AriaRole.LINK, new FrameLocator.GetByRoleOptions().setName("Learning Paths")).click();

        String text = (frameLocator.locator(".inner-box h1").textContent());
        System.out.println("Text is "+text);
    }

    @Test
    public void screenShotTest(){
        page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get("pagescreenshot.png")));
        Locator isLocatorDisplayed = page.getByPlaceholder("Hide/Show Example");
        isLocatorDisplayed.screenshot(new Locator.ScreenshotOptions().setPath(Paths.get("locatorscreenshot.png")));
        page.locator("#hide-textbox").click();
        page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get("pagepostscreenshot.png")));

    }
}
