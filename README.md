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
  `Waits` centralizes the existing explicit wait used by menu transitions; its
  duration and behavior are unchanged.
- **Workflows and test data:** `SwagLabsWorkflows` contains the repeated
  standard-user login setup shared by homepage and product tests.
  Assertions remain in test classes. The login `DataProvider` stays local to
  `LoginTests` because no other tests consume that dataset.
- **Driver and diagnostics:** `DriverFactory` already owns browser creation,
  configuration, and thread-local lifecycle, so it remains the single driver
  entry point. The current suite has no screenshot retention or failure
  attachment policy; no listener or screenshot framework was added without one.
  Existing TestNG/Allure reporting remains in place. Standard argument and state
  exceptions provide actionable configuration errors; custom exception types
  would not add useful recovery or classification here.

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
