# Copilot instructions

## Project context

- This repository is a Java 21, Maven, Selenium 4, and TestNG automation
  project. Read `README.md`, `ARCHITECTURE.md`, and `MIGRATION_REPORT.md` before
  changing the framework.
- Preserve `FRAMEWORK_AUDIT.md`; it is a historical audit artifact and may be
  untracked in a developer checkout.
- Keep changes evidence-based and focused. Do not refactor working components
  or add dependencies unless requested and justified.

## Framework conventions

- Use `DriverFactory` for browser creation and the `BaseTest` method lifecycle.
  Do not instantiate browsers ad hoc or reuse sessions across tests.
- Use `EnvironmentConfiguration`, `ConfigurationManager`, and
  `TimeoutConfiguration` for settings. Use `Waits` and meaningful conditions;
  do not add `Thread.sleep`, implicit waits, unbounded retries, or broad
  exception suppression.
- Keep assertions in test classes. Page objects and components expose
  interactions and state, not test expectations. Prefer composition and focused
  components over a larger base class.
- Keep mutable test and page state method-local. Do not enable global parallel
  application execution unless tests use isolated application data and an
  explicit safe validation demonstrates independence.
- Keep non-secret fixtures in properties resources. Supply secrets only through
  approved environment variables or system properties. Never place secrets or
  sensitive values in source, logs, screenshots, or report parameters.

## Validation and safety

- Prefer the smallest safe Maven test selection. Driver/configuration smoke
  tests do not navigate to public application sites.
- The Swag Labs demo, XPath exercise form, and social links are external live
  targets. Do not run stateful UI tests against them without explicit
  authorization and an approved test environment.
- Do not treat production-host validation as permission to test an
  unapproved host. Never bypass it.
- Do not claim cross-browser, Grid, parallel UI, or full regression success
  unless those checks were actually run in an appropriate environment.
- Report skipped checks and technical limitations plainly. Update relevant
  documentation when behavior or configuration changes.
- Do not commit or push unless the user explicitly asks.
