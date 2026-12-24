# Contributing

## Prerequisites

- JDK 21.
- Maven 3.x (no Maven wrapper or Maven distribution is committed).
- Chrome for the default local smoke test. Selenium Manager resolves the
  driver; a fresh machine may need network/proxy access.
- Optional: Firefox or Edge for browser-specific work, a Selenium Grid URL for
  remote execution, and Allure CLI for HTML reports.

Check the installed tools with `java -version`, `mvn -version`, and
`allure --version`. The current safe validation evidence is documented in
[MIGRATION_REPORT.md](MIGRATION_REPORT.md).

## Configure a local run

For safe local checks, use the smoke group and headless Chrome:

```powershell
mvn '-Dtest=utils.ConfigurationManagerTest,utils.TimeoutConfigurationTest,utils.DriverFactorySmokeTest,utils.PrivacySanitizerTest,utils.EnvironmentConfigurationTest' '-Dgroups=smoke' '-Dwebdriver.headless=true' test
mvn '-Dtest=utils.DriverFactoryParallelSmokeTest' '-Dtest.threadCount=2' '-Dwebdriver.headless=true' test
```

The first command does not navigate to an application site. The second starts
separate local browsers in two worker threads; it validates driver/thread
isolation only, not the safety of parallel UI regression tests.

The public Swag Labs demo and the third-party XPath form are live sites. Do not
run the regression group against them without explicit authorization and an
approved target. To run an authorized QA regression, configure the password
from an approved secret store and execute:

```powershell
$env:APP_ENV = 'qa'
$env:SWAGLABS_PASSWORD = '<approved test secret>'
mvn '-Dgroups=regression' '-Dwebdriver.browser=chrome' '-Dwebdriver.headless=true' test
```

Use `-Dtest=LoginTests` or `-Dtest=LoginTests#login` with Surefire to select a
class or method. `-Dgroups=smoke` and `-Dgroups=regression` select the respective
TestNG groups. Avoid `mvn clean test` when only a safe smoke run is intended; it
also discovers public-site UI tests.

## Add a test or page object

1. Put new TestNG cases under `src/test/java/tests/SwagLabs`. Preserve existing
   assertions and keep assertions in the test class.
2. Extend `BaseTest` for browser lifecycle. Do not create WebDrivers directly
   in tests; use `DriverFactory` through the provided test base.
3. Keep browser and mutable page/test state local to each test method. Do not
   enable global parallelism or share an application account/state across
   workers without an isolated environment and explicit evidence of safety.
4. Put page-specific locators and actions in the relevant page object. Place
   reusable cross-page UI behavior in a focused component. Keep the base page
   small and use `SwagLabsWorkflows` only for repeated business sequences.
5. Use `Waits` and `TimeoutConfiguration` for condition-based synchronization.
   Do not add fixed sleeps, implicit waits, broad exception suppression, or
   retries without a demonstrated transient failure and a bounded policy.
6. Put non-secret, reusable values in the properties fixtures. Put credentials
   only in `SWAGLABS_PASSWORD` or `-Dswaglabs.password`; never include them in
   source, test names, logs, screenshots, or report parameters.
7. Mark UI tests with the existing groups and listener conventions. Keep
   utilities that do not navigate to a site in the smoke group.

If adding an environment, use only an approved non-production endpoint. QA is
the only profile with a supplied URL; SIT, UAT, and staging require explicit
configuration. The production guard is a safety check, not permission to test
an unapproved host.

## Reports and logs

Test results go to `target/surefire-reports` and Allure results to
`target/allure-results`. Generate and view an Allure report with:

```powershell
allure generate target/allure-results --clean -o target/allure-report
allure open target/allure-report
```

Or use `allure serve target/allure-results` for a temporary local server. Set
`LOG_LEVEL` to `DEBUG`, `INFO`, `WARN`, or `ERROR`; default is `INFO`. Failure
screenshots are restricted to the approved Swag Labs host and editable fields
are cleared first. Browser logs are opt-in. Do not enable them with sensitive
test data. Page source is intentionally not attached.

## Before submitting

- Run the smallest safe test command that covers the change, then run broader
  tests only against an approved isolated environment.
- Review `git diff --check` and `git status`; do not commit generated reports,
  secrets, or the historical `FRAMEWORK_AUDIT.md`.
- Update README or architecture documentation when behavior or configuration
  changes. Record unrun or unsafe validation as skipped; do not report it as
  passing.
- Do not commit or push unless the user explicitly requests it.
