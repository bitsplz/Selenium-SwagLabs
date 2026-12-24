# Changelog

Changes are listed newest first. Commit references identify the implementation
phases already present on `selenium-modernization`.

## Unreleased

- Added final architecture, contribution, migration/verification, and
  repository-specific AI coding documentation.
- No framework code, dependencies, test behavior, or CI configuration changed
  in this documentation phase.

## 2026-12-24

### Environment-aware execution - `4568908`

- Added QA, SIT, UAT, and staging profiles with URL overrides and
  production-like host checks.
- Removed the checked-in demo password from current properties and required
  secrets from environment variables or system properties.
- Added smoke/regression groups and an isolated parallel WebDriver smoke test.
- Kept the application regression suite serial because it uses shared public
  sites.

### Privacy-aware reporting - `d1f303d`

- Added Allure listener metadata, failure screenshots with editable-field
  clearing, opt-in browser warnings/errors, and sanitized exception details.
- Added SLF4J with Logback and contextual test logging.
- Omitted page source attachments because arbitrary page content cannot be
  safely sanitized.

### Test reliability - `2fdda41`

- Centralized `Duration`-based timeouts and condition-based waits.
- Corrected the Enter-key login path, made the social-window assertions
  meaningful, and ensured the XPath test's soft assertions are evaluated.
- Replaced positional inventory targeting with product-name-based locators and
  externalized non-secret test fixtures.

### Framework architecture - `e31fa85`

- Separated page interactions into page objects and composed reusable
  components.
- Added a reusable Swag Labs login workflow and clarified configuration,
  wait, and test responsibilities.

### WebDriver management - `1f85893`

- Centralized local and Grid driver creation, Selenium Manager usage, browser
  options, per-thread sessions, and teardown.
- Removed hardcoded executable paths and the separate driver-manager
  dependency.

### Dependency modernization - `d20502f`

- Updated the project to Java 21 and Selenium 4.55.0 while retaining TestNG.
- Aligned Allure and logging dependencies with the existing Maven test stack.
