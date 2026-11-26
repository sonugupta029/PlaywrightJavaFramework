# Playwright Java Framework

UI and API test automation for the **EventHub** practice app
(<https://eventhub.rahulshettyacademy.com>), built with **Playwright for Java**, **TestNG** and **Gradle**.

The framework uses the **Page Object Model**, reads settings from a properties file, drives
data-driven tests from JSON, and runs on GitHub Actions on every push and pull request.

---

## Tech stack

| Tool | Version | Used for |
|---|---|---|
| Java | 25 (17+ should work) | Language |
| Gradle (wrapper) | 9.6.0 | Build and test runner — no install needed, use `./gradlew` |
| Playwright for Java | 1.64.0 | Browser automation (Chromium, Firefox, WebKit) and API calls |
| TestNG | 7.12.0 | Test framework, suites, groups, data providers |
| Allure TestNG | 3.0.0 (BOM) | Test results for Allure reports |
| JsonPath / Gson | 3.0.0 / 2.14.0 | Reading JSON test data and API responses |

---

## Project structure

```
PlaywrightFramework/
├── .github/workflows/playwright.yml   # CI pipeline (GitHub Actions)
├── build.gradle.kts                   # Dependencies, test task, `playwright` CLI task
├── gradlew / gradlew.bat              # Gradle wrapper — use these, not a local gradle
└── src/test/
    ├── java/
    │   ├── tests/                     # Test classes
    │   │   ├── BaseTest.java          # Shared setup: reads config, launches browser, opens page
    │   │   └── ...                    # See "Test classes" below
    │   ├── pages/                     # Page objects (one class per screen)
    │   │   ├── LoginPage.java
    │   │   ├── DashboardPage.java
    │   │   ├── AdminEventsPage.java
    │   │   ├── EventsPage.java
    │   │   ├── BookingFormPage.java
    │   │   ├── MyBookingsPage.java
    │   │   └── BookingDetailsPage.java
    │   └── utils/
    │       └── DataProviderUtil.java  # Loads a JSON array into TestNG data provider rows
    └── resources/
        ├── config.properties          # Browser + environment settings
        ├── testng.xml                 # Default suite (run by `./gradlew test`)
        ├── testng_smoke.xml           # Smoke suite (tests in the "smoke" group)
        ├── eventBookingData.json      # Data for FrameworkBuildDataDrivenTest
        ├── testData_TC1.json          # Data for DataProviderDemoTest
        ├── events_4.json, events_6.json  # Mock API responses for MockWebTest
        └── allure.properties          # Allure results folder
```

---

## Prerequisites

1. **JDK 17 or newer** (CI uses Temurin JDK 25). Check with `java -version`.
2. **Git**.
3. Nothing else — Gradle is downloaded by the wrapper, and browsers are installed by Playwright (next section).

---

## Getting started

```bash
# 1. Clone
git clone git@github.com:sonugupta029/PlaywrightJavaFramework.git
cd PlaywrightJavaFramework

# 2. Install Playwright browsers (one time; downloads Chromium, Firefox and WebKit)
./gradlew playwright --args="install"

# 3. Run the tests
./gradlew test
```

On Windows use `gradlew.bat` instead of `./gradlew`.

> On a fresh Linux machine, use `--args="install --with-deps"` to also install the system libraries the browsers need.

---

## Configuration

Settings live in `src/test/resources/config.properties`:

```properties
browser=firefox          # chrome | firefox | safari
env=qa                   # qa | prod | dev
qa.baseurl=https://eventhub.rahulshettyacademy.com/login
prod.baseurl=https://prod.eventhub.rahulshettyacademy.com/login
dev.baseurl=https://google.com
```

`BaseTest` picks the URL with the key `<env>.baseurl`, so `env=qa` uses `qa.baseurl`.

### Overriding from the command line

Command-line values take priority over the file:

```bash
./gradlew test -Dbrowser=chrome
./gradlew test -Dbrowser=firefox -Denv=qa
```

| Value | Browser launched |
|---|---|
| `chrome` | Chromium |
| `firefox` | Firefox |
| `safari` | WebKit (Safari's engine) |

> **Note:** the value is not case-sensitive (`Firefox` works too); anything other than `firefox` or
> `safari` falls back to Chromium.
> Gradle runs tests in a separate JVM, so `build.gradle.kts` forwards `-Dbrowser` and `-Denv`
> to the tests — keep those lines if you change the test task.

### Headed vs headless

- **Locally**, browsers open a visible window so you can watch the test.
- **On CI** (when the `CI` environment variable is set, as GitHub Actions does), they run headless.

To try headless locally: `CI=true ./gradlew test`.

---

## Running tests

| What | Command |
|---|---|
| Default suite (`testng.xml`) | `./gradlew test` |
| Force a rerun when Gradle says `UP-TO-DATE` | `./gradlew test --rerun` |
| Another browser | `./gradlew test -Dbrowser=firefox` |

### Choosing which tests run

`./gradlew test` runs the suite file set in `build.gradle.kts`:

```kotlin
useTestNG {
    suites("src/test/resources/testng.xml")
}
```

- To add or remove test classes, edit `testng.xml` (several are commented out today; only
  `FrameworkBuildDataDrivenTest` is active).
- To run the smoke suite, change the path to `src/test/resources/testng_smoke.xml`, or
  uncomment `includeGroups("smoke")`.

Tests are tagged smoke with `@Test(groups = {"smoke"})`.

---

## Test classes

### Framework tests

These extend `BaseTest` and use page objects, so they follow `config.properties` and the
`-Dbrowser` / `-Denv` options.

| Class | What it covers |
|---|---|
| `FrameworkBuildDataDrivenTest` | **Main end-to-end flow**, data-driven from `eventBookingData.json`: log in → create an event as admin → find it on the Events page → book tickets → check the seat count went down |
| `FrameworkBuildTest` | Same flow with page objects, without the data provider |
| `EventHubBookingPageObjectTest` | Opens My Bookings, cancels the first booking and checks it is removed |

Each run adds a timestamp to the event title (for example `Playwright Demo 1764151234567`), so
reruns never find events left over from earlier runs. `BaseTest` closes the browser after every test.

### Learning examples

These were written while learning Playwright, before the framework existed, and are kept for
reference. Each one sets up its own browser and URLs in the class itself, so they always run on
Chromium against the URLs written in the test, and **`config.properties`, `-Dbrowser` and
`-Denv` do not apply to them**. They are not part of the framework design — new tests should
follow the framework tests above.

| Class | What it demonstrates |
|---|---|
| `BasicTest` | The full EventHub flow written without page objects, with tracing |
| `APITesting` | API tests with Playwright's `APIRequestContext`: login, create event, get events |
| `MockWebTest` | Network mocking: `page.route()` returns `events_6.json` instead of the real API; redirects a booking request |
| `MoreUIValidationTest` | Child windows/tabs and form controls on the practice login page |
| `UIValidationsContinuedTest` | Hidden elements, dialogs and screenshots on the AutomationPractice page |
| `DataProviderDemoTest` | TestNG data providers: arrays, HashMap and JSON |

---

## Writing a new test

1. Put any new screen's locators and actions in a page object under `src/test/java/pages/`.
2. Create a test class under `src/test/java/tests/` that `extends BaseTest`. You get `page` and `baseURL` ready to use:

   ```java
   public class MyNewTest extends BaseTest {
       @Test
       public void userCanLogIn() {
           LoginPage loginPage = new LoginPage(page, baseURL);
           loginPage.login();
           new DashboardPage(page).waitForEventsToLoad();
       }
   }
   ```

3. For data-driven tests, add a JSON array to `src/test/resources/` and load it with
   `DataProviderUtil.getJsonDataToMap("/src/test/resources/<file>.json")` in a `@DataProvider`.
4. Add the class to `testng.xml` so `./gradlew test` picks it up.

**Locator tips** used in this framework:

- Prefer `getByRole`, `getByLabel`, `getByPlaceholder` and `getByTestId` over CSS selectors.
- `filter(setHasText(...))` matches text that *contains* the value, so "Playwright Demo" also
  matches "Playwright Demo 1". Use an exact match when titles can overlap:

  ```java
  cards.filter(new Locator.FilterOptions()
          .setHas(page.getByText(title, new Page.GetByTextOptions().setExact(true))));
  ```

---

## Reports and debugging

| Output | Location | How to open |
|---|---|---|
| Console pass/fail | Terminal | Printed as `PASSED` / `FAILED` per test |
| Gradle HTML report | `build/reports/tests/test/index.html` | Open in a browser |
| TestNG XML results | `build/test-results/test/` | For CI tools |
| Allure results | `build/allure-results/` | `allure serve build/allure-results` (needs the [Allure CLI](https://allurereport.org/docs/install/)) |
| Playwright trace | `trace.zip` (from tests that enable tracing) | `./gradlew playwright --args="show-trace trace.zip"` |
| Screenshots | Project root `*.png` | Written by `UIValidationsContinuedTest` |

`trace.zip`, `*.png` and `.idea/` are listed in `.gitignore`, so generated files stay out of git.

To see your `System.out.println` output in the terminal, set `showStandardStreams = true` in
the `testLogging` block of `build.gradle.kts`.

---

## Continuous integration

`.github/workflows/playwright.yml` runs on every push and pull request to `main` / `master`:

1. Checks out the code and installs Temurin JDK 25.
2. Sets up Gradle with dependency caching.
3. Installs Playwright browsers with `./gradlew playwright --args="install --with-deps"`.
4. Runs `./gradlew test` headless (Chromium against `qa` by default).
5. Uploads the HTML test report as the **test-report** artifact, even if tests fail.

**Run manually with another browser or environment:** GitHub → **Actions** →
**Playwright Tests** → **Run workflow** → choose:

| Input | Options | Default |
|---|---|---|
| Browser | `chrome`, `firefox`, `safari` | `chrome` |
| Environment | `qa`, `prod` | `qa` |

Push and pull request runs always use the defaults.

---

## Troubleshooting

| Problem | Cause / fix |
|---|---|
| Tests run on Chromium although `browser=firefox` | You passed `-Dbrowser=chrome`, or it is one of the learning examples, which do not extend `BaseTest` |
| `Executable doesn't exist` / browser not found | Run `./gradlew playwright --args="install"` |
| No pass/fail lines, task shows `UP-TO-DATE` | Gradle skipped unchanged tests — use `./gradlew test --rerun` |
| `strict mode violation ... resolved to 2 elements` | Locator matches more than one element — make it more specific or use an exact match |
| Browser fails to open on a server / CI | No display — run headless (`CI=true`) |
| `git push` asks for a password and fails | GitHub does not accept passwords; use an SSH remote (`git@github.com:...`) or a personal access token |

---

## Known limitations

- **Shared test data.** Tests create real events and bookings on a shared practice site. Unique
  titles keep runs apart, but the events and bookings are not cleaned up afterwards, and the site
  can be slow to update seat counts (the test reloads for up to about 10 seconds).
- **Test account in code.** `LoginPage` logs in with a shared practice account
  (a public Mailinator test user), so its credentials are kept in the code. For a real
  application, move credentials to environment variables (and GitHub Secrets for CI).
- **Sample environments.** Only `qa` is a real site. `prod` and `dev` are placeholders that
  show how environment switching works.
