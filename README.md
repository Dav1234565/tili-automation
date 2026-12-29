# Tili Test Automation

[![tests](https://github.com/Dav1234565/tili-automation/actions/workflows/tests.yml/badge.svg)](https://github.com/Dav1234565/tili-automation/actions/workflows/tests.yml)

UI and API test automation for [tiliapp.co.il](https://tiliapp.co.il), a Hebrew (RTL) family leisure guide.

**Stack:** Java 21, Selenium WebDriver 4, TestNG, Maven, axe-core, GitHub Actions

## Highlights

- Page Object Model with explicit waits only
- 51 of 61 manual test cases automated, each traceable by its test case ID
- Data-driven tests with TestNG data providers
- Mobile emulation, geolocation and network conditions through Chrome DevTools Protocol
- Accessibility checks with axe-core
- Regression suite runs in CI on every push, with screenshots on failure

## Test suites

| Group | Scope | Target |
|---|---|---|
| `regression` (default) | Search, places, forms, navigation, accessibility | Production |
| `api` | Server-side validation | Production API |
| `demo` | Admin and account flows | Local instance |
| `known-bugs`, `demo-bugs` | Open defects, expected to fail until fixed | Production, local instance |

## Test report

[Software Test Report (STR, PDF, Hebrew)](docs/Tili-STR.pdf): manual test cycle of 61 test cases and 17 documented defects, with severity, reproduction steps and screenshots.

## Running

Requires JDK 21+, Maven and Chrome.

```bash
mvn test                                                    # regression
mvn test -Dheadless=true                                    # without a browser window
mvn test -Dgroups=known-bugs                                # another group
mvn test -Dgroups=demo -DbaseUrl=http://localhost:5175      # local instance
```

API tests read `TILI_API_URL` and `TILI_API_KEY` from the environment.

## Structure

```
src/main/java/.../pages    Page objects
src/test/java/.../tests    Tests by feature, browser setup in BaseTest
```
