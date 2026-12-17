# Kotlin Spring Boot API Test Framework

A Kotlin-based scaffold for writing API integration tests with readable Gherkin scenarios. It combines Cucumber, TestNG, and a Spring test context with an OkHttp transport, API/domain services, Jackson mapping, and scenario-scoped response and timing state. This repository is a test framework/sample project; it does not provide a production API server.

## Key features

- Write API scenarios in Gherkin and run them through Cucumber with TestNG.
- Use Spring-managed test components and dependency injection for step definitions.
- Send `GET`, `POST`, `PUT`, and `DELETE` requests with OkHttp.
- Serialize Kotlin request models to JSON with Jackson and convert Cucumber data tables into test models.
- Assert response status codes, typed response fields, and request duration with AssertJ.
- Run scenarios in parallel and produce a Cucumber HTML report.
- Configure the API base URL and request content type in `src/test/resources/config/config.properties`.

## Requirements

- JDK 17 or later
- Maven

## Run the tests

From the project root, run:

```shell
mvn test
```

The sample scenarios are in `src/test/resources/features/Pet.feature` and target the Swagger Petstore by default. Change `baseUrl` in `src/test/resources/config/config.properties` to point the tests at another compatible API. The HTML report is written to `target/cucumber-reports/cucumber-report.html`.

## Architecture

```text
src/                              Source folder
└── test/
    ├── kotlin/io/github/ksf/     Kotlin test code
    │   ├── api/                  HTTP client, API/domain services, response model, and request timing
    │   ├── cucumber/              Scenario context, Spring/Cucumber configuration, steps, and data-table transformations
    │   ├── model/                 Sample API models
    │   ├── runner/                Cucumber TestNG runner
    │   └── utils/                 JSON and properties helpers
    └── resources/
        ├── config/                API and content-type settings
        ├── features/              Gherkin scenarios
        └── testng.xml             TestNG configuration
```
