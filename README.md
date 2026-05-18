# API Automation Framework

Small Java-based API test framework for `https://api.restful-api.dev`.

The framework covers object create, retrieve, update, delete, list, negative cases, and a few edge checks. It uses Cucumber for readable flows and Rest Assured for HTTP calls.

## What This Demonstrates

- Readable BDD scenarios for API workflows
- Clean separation between steps, actions, clients, and assertions
- Data sharing between API calls using scenario context
- JSONPath-based assertions for flexible response validation
- Setup and cleanup for created test data
- Positive, negative, edge, and contract-lite coverage
- Smoke and full-suite execution from Maven
- A few stricter validation scenarios are tagged `@KnownIssue` because the public API currently accepts requests that would normally be rejected, such as empty create payloads.

## Stack

- Java 17
- Maven
- Rest Assured
- Cucumber
- TestNG
- AssertJ
- JSONPath
- Jackson
- Lombok
- Extent Reports

## Structure

```text
src/main/java/framework
  client      HTTP methods and endpoints
  config      environment and secret handling
  context     scenario-level data sharing
  models      request models
  utils       JSON helpers and request specification builder

src/test/java
  actions           API workflows
  assertions        response checks
  runners           test runners
  stepdefinitions   Cucumber step bindings

src/test/resources
  features          Cucumber feature files
  expected          expected JSON field maps
  schemas           lightweight JSON schema
```

## Key Points

- Steps stay thin and delegate to action/assertion classes.
- API calls are kept inside client classes.
- Scenario data, such as created object id, is stored in `ScenarioContext`.
- `ResponseParser` centralizes access to latest and repeated-call responses, keeping assertions clean and step methods simple.
- Assertions use JSONPath with AssertJ.
- Test data for create/update flows is visible in feature data tables.
- Created objects are cleaned up after scenarios.
- Default execution is sequential; parallel runs are available only through separate profiles.
- Scope is intentionally small; no Spring is used because these tests do not need an application context.
- Retry is limited to idempotent GET calls only, so create/update/delete requests are not repeated accidentally.

## Run

Smoke:

```bash
mvn clean test -Psmoke
```

Full:

```bash
mvn clean test
```

Known API behaviour checks:

```bash
mvn clean test -Pknown-issues
```

Feature-level parallel:

```bash
mvn clean test -Pparallel-features
```

Scenario-level parallel:

```bash
mvn clean test -Pparallel-scenarios
```

Rerun failed scenarios:

```bash
mvn test -Prerun-failed
```

## Environment

Default environment is `dev`.

```bash
mvn clean test -Dtest.env=dev
mvn clean test -Dtest.env=staging
```

API key can be passed through:

```bash
API_KEY=your-key
```

The public object endpoints work without an API key.

## Report

Extent report is generated after a test run:

```text
target/extent-reports/extent-report.html
```

## Note
- If smoke fails with 405, it's an public API rate limiting, not framework failure.
