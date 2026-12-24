# Architecture

## Overview

The project is a Maven test automation framework. TestNG owns test discovery and
execution, Selenium drives local browsers or an optional Grid, and page objects
encapsulate Swag Labs interactions. Allure and SLF4J/Logback provide test
diagnostics.

```mermaid
flowchart LR
    A[Maven and Surefire] --> B[TestNG tests]
    B --> C[BaseTest lifecycle]
    C --> D[Environment configuration]
    C --> E[DriverFactory]
    B --> F[SwagLabs workflows]
    F --> G[Page objects]
    G --> H[Composed page components]
    G --> I[Waits]
    B --> J[ReportingListener]
    J --> K[Allure results]
    J --> L[SLF4J and Logback]
```

## Source layout

```text
src/
  main/
    java/utils/
      ConfigurationManager.java
      TimeoutConfiguration.java
    resources/
      SwagLabs.properties
  test/
    java/
      pageobjects/swaglabs/       Page objects and BasePage
      pageobjects/swaglabs/components/
                                  Waits, AppMenu, inventory/cart/footer components
      tests/SwagLabs/             TestNG UI tests and BaseTest
      utils/                      Driver, environment, logging, and diagnostics
      workflows/                  Reusable business workflows
      SwagLabRunner.xml           Optional TestNG suite definition
    resources/
      environments/               QA, SIT, UAT, and staging profiles
      testdata/                   Non-secret UI fixtures
      allure.properties
      logback-test.xml
```

`ConfigurationManager` is a small classpath-properties loader in main source;
the browser, test, reporting, and Selenium-specific utilities live with the test
code. There is no production application module.

## Test and browser lifecycle

`BaseTest` validates the selected environment before a test starts. Tests marked
`authenticated` also require a password before a browser is created. The
`@BeforeMethod` lifecycle starts one browser per test method through
`DriverFactory`; `@AfterMethod(alwaysRun = true)` calls `quitDriver()` so cleanup
also runs after a failed test.

`DriverFactory` stores each active `WebDriver` in a `ThreadLocal`. It builds
Chrome, Firefox, or Edge options, applies window and timeout configuration, and
chooses a local driver or `RemoteWebDriver` when a Grid URL is configured.
Selenium Manager handles local driver resolution; no executable path or
WebDriverManager dependency is configured. The factory refuses to create a
second session on the same thread.

The TestNG UI suite is intentionally serial. The isolated parallel smoke test
uses a bounded executor to validate distinct thread-local sessions and worker
data, but that is not proof that tests mutating a shared remote demo are safe to
run concurrently.

## Configuration and data

`EnvironmentConfiguration` merges the selected profile with overrides and
validates URLs before browser startup. Environment selection precedence is
`-Dapp.environment`, `APP_ENV`, then `qa`. For configurable URLs, precedence is
the system property, environment-specific variable, general environment
variable, then profile value. The supported profiles are `qa`, `sit`, `uat`, and
`staging`; only QA has a supplied application URL. The other profiles require
an organization-provided URL. Production and clearly production-like hosts are
rejected.

The demo password is not part of the current checked-out properties. Supply it
through `SWAGLABS_PASSWORD` or `-Dswaglabs.password`; do not commit secrets or
log their values. Non-secret user names, product names, and expected UI values
are in properties files. The UI tests do not create unique accounts on the
remote application; consequently, the shared public demo is not approved for
parallel regression execution.

## Page objects and workflows

`BasePage` holds the driver and common waits and delegates common navigation,
cart, and footer behavior to composed components. `HomePage`, `LoginPage`, and
`ProductPage` own page-level locators and actions. Reusable behavior such as
inventory selection and menu actions belongs to small components rather than a
large base class.

`SwagLabsWorkflows` currently centralizes the standard-user login sequence
shared by homepage and product tests. It returns page objects and does not own
test assertions. Assertions stay in TestNG test classes. Add more workflows
only when a repeated business sequence needs a single source of truth.

`Waits` wraps `WebDriverWait` with `Duration`-based timeouts and meaningful
conditions for visible/clickable elements, window counts, and titles. Locator
conditions re-query elements while polling. The framework does not combine
implicit waits with explicit waits, use fixed sleeps, or enable automatic
retries.

## Reporting, logging, and privacy

`ReportingListener` records test status, duration, browser context, suite
metadata, and SLF4J MDC context. Allure's TestNG adapter supplies test results
and labels; page/workflow methods use `@Step` only for useful actions.

`FailureDiagnostics` only captures browser attachments on the Swag Labs host
allowlist (or an explicitly enabled local `data:` fixture). It clears editable
fields before screenshots, omits page source, and leaves browser console logs
disabled by default. `PrivacySanitizer` redacts known secret values and
credential-like text from failure details. Logback writes test/thread/browser
context without test arguments. Treat any enabled browser log attachment as
potentially sensitive even after redaction.

## Deliberately deferred capabilities

BiDi, network interception, Shadow DOM helpers, and relative locators are not
implemented: current tests have no verified use case that justifies their
complexity. Selenium Grid support is implemented but has not been validated
against a Grid endpoint. Browser options exist for Chrome, Firefox, and Edge;
only Chrome lifecycle behavior has been exercised in the recorded safe runs.
