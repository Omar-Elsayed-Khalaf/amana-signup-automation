# Amana Signup Automation

Automated UI test of the amana signup flow (`https://web.amana.app`) **up to the password page**, built with **Selenium 4, Java, Maven, and TestNG**. Runs cross-browser on Chrome and Firefox and produces an ExtentReports HTML report.

---

## Scope

`Landing → Email → Name → Password`

The flow stops at the Password page — the assessment endpoint. The final Continue is intentionally not clicked, which keeps runs deterministic by avoiding email verification.

---

## Prerequisites

- JDK 17+
- Maven 3.8+
- Google Chrome and Mozilla Firefox

Selenium 4's built-in Selenium Manager resolves driver binaries automatically — no manual driver setup.

---

## Running the tests

Full cross-browser suite (Chrome + Firefox):

```bash
mvn clean test
```

Headless:

```bash
mvn clean test -Dheadless=true
```

The HTML report is written to `target/reports/extent-report.html` and is tagged by browser so Chrome and Firefox results can be filtered separately.

---

## Project structure

```
src/main/java/com/amana/
  pages/    BasePage, LandingPage, EmailPage, NamePage, PasswordPage
  utils/    DriverFactory, ConfigReader, EmailGenerator, JsonDataReader, Waiter
src/test/java/com/amana/
  base/       BaseTest
  data/       TestData
  tests/      SignupTest
  listeners/  ExtentReportListener
src/test/resources/
  config.properties
  testdata.json
testng.xml
```

---

## Design overview

**Architecture**

Page Object Model with one object per UI screen. `BasePage` holds the driver and wraps all interactions; synchronization is delegated to a dedicated `Waiter`. Stateless helpers (`DriverFactory`, `ConfigReader`, `EmailGenerator`, `JsonDataReader`) are composed, not inherited. Configuration and test data are separated from test logic.

**Locators**

The app is react-native-web with no stable IDs, so locators use exact visible text and label-to-input structure. Exact text matching (`normalize-space(text())='...'`) prevents collisions such as "Password" matching "Confirm Password".

**Synchronization**

All waits are explicit (`FluentWait`, ignoring stale-element exceptions); no implicit wait is set. Dynamic elements are handled by waiting on the relevant condition — element visibility for validation messages, and the SVG `fill` attribute for the password rules that update reactively as the user types. React controlled inputs are cleared via key events, since `clear()` is unreliable against React state.

**Data-driven testing**

Boundary and negative cases (name length, invalid input, password rules) run through TestNG `@DataProvider`, so adding a case is a single data row with no change to test logic.

**Cross-browser**

Chrome and Firefox run from `testng.xml` via a `browser` parameter that flows into `DriverFactory`. Adding a browser is a new `<test>` block.

---

## Assumptions & possible improvements

- Stopping at the Password page is treated as the intended boundary.
- With stable test hooks (`data-testid`) from the app, text/structural locators could be replaced with more robust selectors.
- Further work: retry logic for flaky steps, screenshot-on-failure in the report, and thread-safe parallel execution.