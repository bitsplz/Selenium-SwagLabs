# Selenium-SwagLabs Automation

Test automation for the Swag Labs demo, using Java, Selenium WebDriver, TestNG,
and Maven. The application and XPath exercise tests use live public websites;
the safe driver/configuration smoke tests do not navigate to them.

## Documentation

- [Architecture](ARCHITECTURE.md)
- [Changelog](CHANGELOG.md)
- [Contributing](CONTRIBUTING.md)
- [Migration and verification report](MIGRATION_REPORT.md)
- [Copilot coding instructions](.github/copilot-instructions.md)


## Installation
### Prerequisites

- JDK 21.
- Maven 3.x. The repository does not include a Maven wrapper or pin a Maven
  distribution; check the installed versions with `java -version` and
  `mvn -version`.
- Chrome for the default local smoke test. Selenium Manager resolves the driver.
  Driver downloads may require network or proxy access on a fresh machine.
- Allure CLI only when generating or opening an HTML report.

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

This command includes UI regression tests against the public Swag Labs demo and
the public XPath exercise page. It is not a safe-only smoke command.

OR
> Execute the [xml runner](src/test/java/SwagLabRunner.xml) to run all tests in the project

The TestNG XML suite is not selected by the Maven configuration; run it with a
TestNG-capable IDE/runner. Maven commands below use Surefire test and group
selection.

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

The regression UI tests run serially against the shared public demo site. The
factory stores sessions per thread and accepts W3C browser options for local or
`RemoteWebDriver` sessions; an isolated parallel smoke test verifies independent
sessions without visiting or changing an application site.

The dedicated safe driver lifecycle check can be run with
`mvn -Dtest=utils.DriverFactorySmokeTest test`. It starts a browser without
navigating to a public site and verifies session capabilities, window sizing, and
thread-local cleanup.

### Environment, secrets, and test data

Select an environment with `-Dapp.environment=qa|sit|uat|staging` or `APP_ENV`;
the default is `qa`. The QA profile uses the existing Swag Labs demo URL. No SIT,
UAT, or staging endpoints were supplied, so those profiles intentionally have no
default URL and require an explicit override before a browser can start. Production
profiles and production-like hosts are rejected.

Base URL precedence is `-Dapp.baseUrl`, `APP_BASE_URL_<ENV>`, `APP_BASE_URL`, then
the selected profile's default. Environment-specific suffixes are `QA`, `SIT`,
`UAT`, and `STAGING`. The app URL must be HTTPS, must identify the selected
non-production environment (except the known QA demo and localhost), and must
not include URL credentials, a query, or a fragment. The auxiliary XPath demo
URL can be overridden with `-Dapp.xpathTestUrl` or `APP_XPATH_TEST_URL`.

The demo password is never stored in the repository. Supply it using
`SWAGLABS_PASSWORD` or `-Dswaglabs.password`; authenticated tests fail before
driver startup if it is missing. `SWAGLABS_USERNAME` or `-Dswaglabs.username`
can override the non-secret sample account name. Non-secret test fixtures are
externalized to `src/main/resources/SwagLabs.properties` and
`src/test/resources/testdata/SwagLabs.properties`; no test creates persistent
application data, and each test method gets a fresh browser session.

Run configuration and driver checks without visiting application sites:

```powershell
mvn '-Dtest=utils.ConfigurationManagerTest,utils.TimeoutConfigurationTest,utils.DriverFactorySmokeTest,utils.PrivacySanitizerTest,utils.EnvironmentConfigurationTest' '-Dgroups=smoke' '-Dwebdriver.headless=true' test
mvn '-Dtest=utils.DriverFactorySmokeTest' '-Dwebdriver.headless=true' test
```

Run the isolated, multi-thread driver check (2 threads by default; configurable
from 2 through 4 with `-Dtest.threadCount=N` or `TEST_THREAD_COUNT=N`):

```powershell
mvn '-Dtest=utils.DriverFactoryParallelSmokeTest' '-Dtest.threadCount=2' '-Dwebdriver.headless=true' test
```

Choose a browser with `-Dwebdriver.browser=chrome|firefox|edge`; for example:

```powershell
mvn '-Dtest=utils.DriverFactorySmokeTest' '-Dwebdriver.browser=firefox' '-Dwebdriver.headless=true' test
```

The application regression suite is not run in parallel. Parallelizing live-site
workflows remains disabled because there is no isolated SIT/UAT/staging endpoint
or evidence that the shared public demo and third-party test page are safe for
concurrent mutation. A full `mvn clean test` includes those live-site regression
flows. Run them with `-Dgroups=regression`; the QA demo is the only supplied
application endpoint; use it only with an authorized test secret:

```powershell
$env:APP_ENV = 'qa'
$env:SWAGLABS_PASSWORD = '<secret from your approved secret store>'
mvn '-Dgroups=regression' '-Dwebdriver.browser=chrome' '-Dwebdriver.headless=true' test
```

For SIT, UAT, and staging, supply the real environment URL provided by your
organization; the examples below intentionally use placeholders rather than
inventing endpoints. The host must identify the selected environment.

```powershell
# SIT
$env:APP_ENV = 'sit'
$env:APP_BASE_URL_SIT = 'https://sit.<your-domain>/'
$env:SWAGLABS_PASSWORD = '<secret from your approved secret store>'
mvn '-Dgroups=regression' '-Dwebdriver.browser=chrome' '-Dwebdriver.headless=true' test

# UAT
$env:APP_ENV = 'uat'
$env:APP_BASE_URL_UAT = 'https://uat.<your-domain>/'
$env:SWAGLABS_PASSWORD = '<secret from your approved secret store>'
mvn '-Dgroups=regression' '-Dwebdriver.browser=chrome' '-Dwebdriver.headless=true' test

# Staging
$env:APP_ENV = 'staging'
$env:APP_BASE_URL_STAGING = 'https://staging.<your-domain>/'
$env:SWAGLABS_PASSWORD = '<secret from your approved secret store>'
mvn '-Dgroups=regression' '-Dwebdriver.browser=chrome' '-Dwebdriver.headless=true' test
```

Use Maven's `-Dtest=ClassName#methodName` to select an individual test or method.
Maven is the repository's supported build runner; no Gradle build is maintained.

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
  `LoginTests` because no other tests consume that dataset. Environment profiles
  and non-secret datasets are externalized; the required password comes only from
  a system property or environment variable.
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
  Per-method browser sessions remain isolated; app regression remains serial
  because the only configured app endpoint is a shared public demo site.
- **Locators and test data:** inventory actions now locate cards by product name
  rather than fragile list positions. Login users, cart products, and the XPath
  demonstration URL live in external property fixtures instead of test methods.
  Application IDs and existing class selectors remain where the
  repository provides no verified test-specific attributes; no `data-test`
  attributes were assumed. The XPath exercise intentionally retains relative
  XPath examples, and no absolute XPath was found. Mutable page objects and
  soft assertions are now method-local; an isolated smoke test uses a unique
  generated identifier per worker, independent thread-local browser sessions,
  and concurrent browser-metadata/log-context updates.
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
Environment metadata, including the selected non-production application
environment, is written to the Allure results directory. Regression UI tests
remain serial. The parallel smoke test independently validates thread-local
session isolation and teardown without enabling parallel application workflows.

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

The repository also contains tracked `allure-results/` and
`test-output/emailable-report.html` artifacts from earlier runs. They are
historical samples, not evidence of the current branch's latest test results.
Use `target/allure-results` and `target/surefire-reports` for new local runs.
