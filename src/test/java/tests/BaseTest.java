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

        Properties prop = new Properties();
        try (FileInputStream fis = new FileInputStream("src/test/resources/config.properties")) {
            prop.load(fis);
        }
        String browserName = System.getProperty("browser") != null ? System.getProperty("browser")
                : prop.getProperty("browser");
        String envName = System.getProperty("env") != null ? System.getProperty("env")
                : prop.getProperty("env");

        playwright = Playwright.create();

        //        Browser browser = playwright.webkit().launch();//safari
//        Browser browser = playwright.firefox().launch();
//        Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setChannel("chrome")
//                .setHeadless(false)); // channel for browser specify

        // Headless on CI (GitHub sets CI=true, no display there); headed locally.
        boolean headless = System.getenv("CI") != null;
        BrowserType.LaunchOptions opts = new BrowserType.LaunchOptions().setHeadless(headless);

        if ("firefox".equalsIgnoreCase(browserName)) {
            browser = playwright.firefox().launch(opts);
        } else if ("safari".equalsIgnoreCase(browserName)) {
            browser = playwright.webkit().launch(opts);
        } else {
            browser = playwright.chromium().launch(opts);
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

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        // Close the browser and Playwright after every test so runs don't leak processes.
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
        // Stop tracing and export it into a zip archive.
//        context.tracing().stop(new Tracing.StopOptions()
//                .setPath(Paths.get("trace.zip")));
    }

}
