# Selenium-SwagLabs Automation
> Example project developed to perform automated tests on the website [SwagLabs](https://www.saucedemo.com/)


## Installation
### Clone

- Clone this repository to your local machine using the command below:
```
	$ git clone https://github.com/bitsplz/Selenium-SwagLabs.git
```

### Execution

> Execute the command to run all tests in the project
```
	$ mvn clean test
```
OR
> Execute the [xml runner](src/test/java/SwagLabRunner.xml) to run all tests in the project

### Browser configuration

Tests create an independent browser session for each test method. Selenium Manager
automatically resolves local browser drivers; no driver executable path or separate
driver-manager library is required. Configuration can be supplied as Java system
properties (shown below) or the corresponding environment variables:

| System property | Environment variable | Default |
| --- | --- | --- |
| `webdriver.browser` | `WEBDRIVER_BROWSER` | `chrome` (`chrome`, `firefox`, or `edge`) |
| `webdriver.headless` | `WEBDRIVER_HEADLESS` | `false` |
| `webdriver.browserVersion` | `WEBDRIVER_BROWSER_VERSION` | unset |
| `webdriver.grid.url` | `WEBDRIVER_GRID_URL` | unset (local browser) |
| `webdriver.window.width` | `WEBDRIVER_WINDOW_WIDTH` | `1440` |
| `webdriver.window.height` | `WEBDRIVER_WINDOW_HEIGHT` | `900` |
| `webdriver.timeout.pageLoad` | `WEBDRIVER_PAGE_LOAD_TIMEOUT` | `30` seconds |
| `webdriver.timeout.script` | `WEBDRIVER_SCRIPT_TIMEOUT` | `10` seconds |
| `webdriver.timeout.explicitWait` | `WEBDRIVER_EXPLICIT_WAIT_TIMEOUT` | `10` seconds |

For example, `mvn -Dwebdriver.browser=firefox -Dwebdriver.headless=true test`
selects headless Firefox. `webdriver.browserVersion` is passed as the W3C
`browserVersion` capability, allowing Selenium Manager to select a local browser
version where supported and Grid to select a matching remote node.

The test runner remains serial. The factory stores sessions per thread and accepts
W3C browser options for local or `RemoteWebDriver` sessions, but method-level
parallelism is intentionally not enabled while existing test classes keep mutable
page-object fields.

The dedicated safe driver lifecycle check can be run with
`mvn -Dtest=utils.DriverFactorySmokeTest test`. It starts a browser without
navigating to a public site and verifies session capabilities, window sizing, and
thread-local cleanup.

### Advanced Selenium capabilities

These features are not enabled because the current tests do not exercise them:
Selenium 4 exposes shadow-root search and relative locators; WebDriver BiDi is a
W3C protocol with console-event APIs, while Selenium's network APIs remain
selectively implemented. The current app has no shadow DOM, spatial-only locator,
console assertion, or network-capture requirement, so adding those paths would
add complexity without a measured benefit. Their API availability is documented,
but this project has only smoke-tested Chrome; cross-browser feature support is
not claimed until verified against a browser matrix. See the [Selenium BiDi](https://www.selenium.dev/documentation/webdriver/bidi/),
[BiDi network](https://www.selenium.dev/documentation/webdriver/bidi/network/),
[element finders and Shadow DOM](https://www.selenium.dev/documentation/webdriver/elements/finders/),
and [locator strategies](https://www.selenium.dev/documentation/webdriver/elements/locators/)
documentation.

### Framework architecture decisions

- **Pages and components:** `BasePage` now provides only WebDriver context and
  common page metadata. Navigation, cart, footer links, and inventory-list
  interactions live in small composed components, so page objects no longer
  inherit unrelated locators and actions. Component locators are kept beside the
  behavior that uses them instead of being split across XPath-fragment properties.
- **Configuration and waits:** `ConfigurationManager` loads packaged properties
  from the classpath and reports missing or unreadable resources rather than
  silently returning empty settings. Page objects no longer reload configuration.
  `TimeoutConfiguration` now provides validated, configurable explicit, page-load,
  and script timeouts; page waits use meaningful conditions rather than a fixed
  60-second timeout.
- **Workflows and test data:** `SwagLabsWorkflows` contains the repeated
  standard-user login setup shared by homepage and product tests.
  Assertions remain in test classes. The login `DataProvider` stays local to
  `LoginTests` because no other tests consume that dataset.
- **Driver and diagnostics:** `DriverFactory` already owns browser creation,
  configuration, and thread-local lifecycle, so it remains the single driver
  entry point. TestNG's existing Allure adapter supplies test status, duration,
  descriptions, exception reporting, and feature/severity labels. A focused
  listener adds safe environment metadata and structured execution logs. On
  failure, screenshots are limited to the Swag Labs host and editable fields are
  cleared first; page source is omitted because arbitrary page content cannot be
  reliably sanitized. Browser console output is off by default and can be
  enabled with `-Dreport.browserLogs.onFailure=true`; only warnings/errors from
  the allowlisted host are attached after redaction. Retry reporting is
  unnecessary because no retry mechanism is configured. Standard argument and state
  exceptions provide actionable configuration errors; custom exception types
  would not add useful recovery or classification here.

### Test reliability decisions

- **Synchronization:** `TimeoutConfiguration` is the single source for page-load,
  script, and explicit-wait timeouts. `Waits` uses Selenium `WebDriverWait`
  (`FluentWait`-based) with locator-based visibility/clickability and window-count
  conditions, and adds the awaited condition to timeout messages. Locator-based
  polling re-finds dynamic elements instead of retaining stale `WebElement`s.
  No implicit waits, fixed sleeps, JavaScript clicks, or retry analyzers are used;
  no existing transient failure justified a retry policy.
- **Test correctness and isolation:** the Enter-key login case now sends Enter
  instead of clicking, so its existing assertions exercise the named path.
  The social-window test waits for all three new windows and now fails on an
  unexpected destination instead of silently passing. The XPath demonstration
  test now calls `assertAll()` so its existing soft assertions affect the result.
  Per-method browser sessions remain isolated; the TestNG suite stays serial.
- **Locators and test data:** inventory actions now locate cards by product name
  rather than fragile list positions. Login users, cart products, and the XPath
  demonstration URL live in the existing properties fixture instead of test
  methods. Application IDs and existing class selectors remain where the
  repository provides no verified test-specific attributes; no `data-test`
  attributes were assumed. The XPath exercise intentionally retains relative
  XPath examples, and no absolute XPath was found.
- **Scope of repeated runs:** the smoke target is limited to the local driver
  lifecycle/configuration and makes no application or third-party-site state
  changes. Ran the following command three serial times on 2026-12-24:

  ```text
  mvn -Dtest=utils.ConfigurationManagerTest,utils.TimeoutConfigurationTest,utils.DriverFactorySmokeTest -Dwebdriver.headless=true test
  ```

  | Run | Tests | Result |
  | --- | ---: | --- |
  | 1 | 7 | Passed; 0 failures, 0 errors, 0 skipped |
  | 2 | 7 | Passed; 0 failures, 0 errors, 0 skipped |
  | 3 | 7 | Passed; 0 failures, 0 errors, 0 skipped |

  These runs verify configuration, browser options, and Chrome session creation,
  sizing, and teardown. They do not exercise public-app workflows, Grid,
  Firefox/Edge, or the external social-window flow; those integrations remain
  unverified because the app suite uses public sites and can mutate remote state.

### Reporting and logging

The existing Allure TestNG adapter records passed, failed, and skipped tests,
execution duration, test descriptions, and exception details. Test classes add
feature and severity labels; login and other page actions use static Allure
steps. Credentials and data-provider arguments are removed from Allure
parameters. Failure messages are sanitized before Allure receives them.

Failure screenshots are captured only on `saucedemo.com` and
`www.saucedemo.com`, after clearing form values; page source is not attached
because it can contain arbitrary user data. Browser console logs are disabled
unless explicitly enabled and are restricted to warning/error entries from the
same host allowlist. Even sanitized browser logs can contain application-specific
data, so enable them only for controlled test data. Logs use SLF4J with Logback;
the console pattern includes suite, test, thread, and browser context without
logging test arguments or credentials. Set `LOG_LEVEL` to `DEBUG`, `INFO`,
`WARN`, or `ERROR` (default `INFO`).

Generate and open a static report:

```text
mvn clean test
allure generate target/allure-results --clean -o target/allure-report
allure open target/allure-report
```

For a temporary local server, use `allure serve target/allure-results`.
Environment metadata is written to the Allure results directory. TestNG remains
serial; thread-aware logging and `ThreadLocal` drivers are ready for a future
parallel run, but existing mutable test fields have not been parallelized.

Reporting validation used a temporary TestNG fixture that loaded only a local
`data:` page. Its passing case produced a passed Allure result with browser and
version metadata plus a static step. Its intentional assertion failure produced
one failed Allure result with a linked, redacted screenshot; the test-result JSON
and Surefire text report contained no fixture credentials or email marker. The
temporary fixture was removed after validation. The safe reporting regression
command is:

```powershell
mvn '-Dtest=utils.PrivacySanitizerTest,utils.ConfigurationManagerTest,utils.TimeoutConfigurationTest,utils.DriverFactorySmokeTest' '-Dwebdriver.headless=true' test
```

This command runs only configuration, sanitization, and local browser lifecycle
tests; it does not navigate to the public demo application.

## Technologies:
- Selenium WebDriver
- Java
- Maven

## Patterns
- Page Object Model

## Reports
* To view allure report, execute the following command:
```
    $ allure serve allure-results
```
* To view testNg report of test, access the file: */test-output/emailable-report.html*
