# Code Review 2 – Test Results

## 1. Introduction

This document records all automated testing carried out for Code Review 2: every report, the console menu, database connection handling and error handling.

All tests are written with JUnit 5, run with Maven, and run automatically on every push and pull request in GitHub Actions.

Results are for commit `391af57` on `develop` (after PR #102), 29 November 2026.

## 2. Testing Environment

| Component | Details |
|---|---|
| Programming Language | Java 25 |
| Testing Framework | JUnit 5 |
| Build Tool | Maven |
| Code Coverage | JaCoCo 0.8.14, reported to Codecov |
| Database | MySQL (`world` database) |
| Database Environment | Docker / Docker Compose |
| Continuous Integration | GitHub Actions |
| IDE | IntelliJ IDEA |

## 3. Test Strategy

| Type | Naming | Database needed | Runs in GitHub Actions job |
|---|---|---|---|
| Unit tests | `*UnitTest.java` | No | **Unit Tests** (and again in **Integration Tests**) |
| Integration tests | `*ReportTest.java`, `AppIntegrationTest.java` | Yes – MySQL container | **Integration Tests** |

- **Unit tests** check logic in isolation: menu input validation, model calculations, report printing, and how every report behaves with a missing connection, invalid input or a database error.
- **Integration tests** check every report query against the real `world` database, and run all 32 reports end-to-end through the console menu.

## 4. Test Cases

### 4.1 Core Country Report Test Cases

**Test Class:** `CountryReportTest.java`

| Test ID | Test Description | Expected Result | Status |
|---|---|---|---|
| CRT-01 | Retrieve all countries | Countries are displayed in descending order of population. | Pass |
| CRT-02 | Filter countries by continent | Only countries from the selected continent are returned. | Pass |
| CRT-03 | Retrieve the top five countries | The five most populated countries are returned. | Pass |

### 4.2 Core City Report Test Cases

**Test Class:** `CityReportTest.java`

| Test ID | Test Description | Expected Result | Status |
|---|---|---|---|
| CIT-01 | Retrieve all cities | Cities are displayed in descending order of population. | Pass |
| CIT-02 | Filter cities by country | Only cities belonging to the selected country are returned. | Pass |
| CIT-03 | Retrieve the top five cities | The five most populated cities are returned. | Pass |

### 4.3 Integration Tests (all reports)

| Test Class | Tests | What is checked |
|---|---:|---|
| `CountryReportTest` | 11 | US-01 to US-06: all 239 countries, continent and region filters, top-N limits match the full report, missing capitals shown as `N/A`, unknown continent returns no rows |
| `CityReportTest` | 14 | US-07 to US-14, US-31, US-32: all 4079 cities, continent/region/country/district filters, top-N limits, largest city is Mumbai (Bombay) |
| `CapitalReportTest` | 8 | US-15 to US-20: ordering, continent and region filters, top-N limits, zero/negative N rejected |
| `PopulationReportTest` | 10 | US-21 to US-29: totals compared with reference SQL, single-value reports, null and blank input |
| `LanguageReportTest` | 5 | US-30: the five languages, speaker counts and percentages compared with reference SQL, ordering |
| `AppIntegrationTest` | 9 | All 32 reports run through the console menu against the database, real connect/disconnect, `main()` start-up |
| **Total** | **57** | |

### 4.4 Unit Tests (no database)

| Test Class | Tests | What is checked |
|---|---:|---|
| `AppMenuUnitTest` | 9 | Menu categories, invalid text and numbers, invalid report selection, N ≤ 0 rejected, blank text rejected, input ending early |
| `AppConnectionUnitTest` | 5 | Failed connection with retries, disconnect without a connection, error while closing |
| `AppReportExecutionUnitTest` | 7 | Every one of the 32 reports runs through the menu when the database fails; unexpected errors are caught |
| `AppBranchUnitTest` | 8 | Negative menu numbers, input ending at different points, closed connection, interrupted retry |
| `PopulationSummaryUnitTest` | 5 | City/non-city population and percentage calculations, zero total gives `N/A` instead of dividing by zero |
| `ModelGettersUnitTest` | 4 | Country, City and CapitalCity models return their values |
| `ReportPrintUnitTest` | 8 | Report printing with empty lists and with rows containing every required column |
| `ReportGuardUnitTest` | 9 | Every report method with no connection, invalid N, null or blank filter, null lists and null rows |
| `ReportSqlErrorUnitTest` | 6 | Every report method returns an empty result and prints an error when the database fails |
| `ReportBranchUnitTest` | 10 | Each part of every input check, `N/A` capital in all country reports, no-match and NULL-total cases |
| **Total** | **71** | |

## 5. Test Execution

Run only the unit tests (no database needed):

```bash
mvn test "-Dtest=*UnitTest" "-Dsurefire.failIfNoSpecifiedTests=false"
```

Run a single test class, for example:

```bash
mvn -Dtest=CountryReportTest test
```

Run all tests with coverage (start the database first):

```bash
docker compose up -d db
mvn clean verify
```

Results can be viewed in IntelliJ IDEA, in `target/surefire-reports/`, and in the GitHub Actions log. The JaCoCo coverage report is written to `target/site/jacoco/index.html` and is also saved as the `jacoco-coverage-report` artifact of every GitHub Actions run.

## 6. Test Results Summary

| Test Class | Type | Total Test Cases | Passed | Failed |
|---|---|---:|---:|---:|
| CountryReportTest | Integration | 11 | 11 | 0 |
| CityReportTest | Integration | 14 | 14 | 0 |
| CapitalReportTest | Integration | 8 | 8 | 0 |
| PopulationReportTest | Integration | 10 | 10 | 0 |
| LanguageReportTest | Integration | 5 | 5 | 0 |
| AppIntegrationTest | Integration | 9 | 9 | 0 |
| AppMenuUnitTest | Unit | 9 | 9 | 0 |
| AppConnectionUnitTest | Unit | 5 | 5 | 0 |
| AppReportExecutionUnitTest | Unit | 7 | 7 | 0 |
| AppBranchUnitTest | Unit | 8 | 8 | 0 |
| PopulationSummaryUnitTest | Unit | 5 | 5 | 0 |
| ModelGettersUnitTest | Unit | 4 | 4 | 0 |
| ReportPrintUnitTest | Unit | 8 | 8 | 0 |
| ReportGuardUnitTest | Unit | 9 | 9 | 0 |
| ReportSqlErrorUnitTest | Unit | 6 | 6 | 0 |
| ReportBranchUnitTest | Unit | 10 | 10 | 0 |
| **Total** | | **128** | **128** | **0** |

`AppIntegrationTest.mainRunsTheWholeApplication` needs the `DB_URL` environment variable. It runs in GitHub Actions, where `DB_URL` is set, and is skipped when the tests are run locally without it.

## 7. Code Coverage

Coverage is measured by JaCoCo and reported by Codecov for every commit on `develop`:

| Commit | Change | Line coverage |
|---|---|---:|
| `fe11532` | JaCoCo and Codecov added (PR #96) | 50.05% |
| `a376c5d` | Resource cleanup and more integration tests (PR #97) | 67.23% |
| `6993861` | All 32 reports tested through the menu, SQL error handling (PR #100) | 92.27% |
| `391af57` | Remaining input-check and menu branches (PR #102) | **97.12%** |

Final result: **981 of 1010 lines covered, 17 partly covered, 12 not covered (97.12%)**.

The remaining uncovered lines are defensive code that the application cannot reach through normal input, such as the `default` case of the report switch and the handler for a missing JDBC driver.

## 8. Conclusion

All 128 automated tests (71 unit, 57 integration) pass, and line coverage is 97.12%. Every one of the 32 reports is tested against the real database and through the console menu, and the error handling for missing connections, invalid input and database failures is tested without a database.

The tests run automatically in GitHub Actions on every push and pull request, so any change that breaks a report is detected before it is merged.