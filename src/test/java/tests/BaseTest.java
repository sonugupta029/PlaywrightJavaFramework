package tests;

import com.microsoft.playwright.*;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class BaseTest {

    Playwright playwright;
    Browser browser;
    Page page;
    //    BrowserContext context;
    String baseURL;

    @BeforeMethod(alwaysRun = true)
    public void setUp() throws IOException {

        FileInputStream fis = new FileInputStream("src/test/resources/config.properties");
        Properties prop = new Properties();
        prop.load(fis);
        String browserName = System.getProperty("browser") != null ? System.getProperty("browser")
                : prop.getProperty("browser");
        String envName = System.getProperty("env") != null ? System.getProperty("env")
                : prop.getProperty("env");

        playwright = Playwright.create();

        //        Browser browser = playwright.webkit().launch();//safari
//        Browser browser = playwright.firefox().launch();
//        Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setChannel("chrome")
//                .setHeadless(false)); // channel for browser specify

        if ("firefox".equals(browserName)) {
            browser = playwright.firefox().launch();
        } else if ("safari".equals(browserName)) {
            browser = playwright.webkit().launch();
        } else {
            browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        }

        System.out.println("Running on browser " + browser.browserType().name());

        page = browser.newPage();
//        context = browser.newContext();
//        context.tracing().start(new Tracing.StartOptions()
//                .setScreenshots(true)
//                .setSnapshots(true)
//                .setSources(true));
        baseURL = prop.getProperty(envName+".baseurl");

    }

    @AfterMethod
    public void tearDown() {
        // Stop tracing and export it into a zip archive.
//        context.tracing().stop(new Tracing.StopOptions()
//                .setPath(Paths.get("trace.zip")));
    }

}
