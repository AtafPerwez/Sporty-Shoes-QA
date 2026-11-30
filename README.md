# Sporty Shoes QA Capstone

A runnable sample Sporty Shoes web app plus a QA framework: Spring Boot, Selenium WebDriver, JUnit 5, REST API tests, a JMeter load plan, and a Postman collection.

## Project boundary

The original capstone application was not provided, so this repository now includes a small local demo application implementing the required shopping flow and API. It uses in-memory data and synthetic accounts for QA practice; it is not production commerce software. The supplied Adidas India storefront remains a documented external reference only. Its tests are disabled; do not load-test or automate purchases on that production site.

## Contents

- `src/test/java`: Selenium UI smoke coverage and REST API contract tests.
- `src/main/java` and `src/main/resources/static`: runnable demo API and storefront.
- `postman/`: importable collection and local environment.
- `jmeter/sporty-shoes-load.jmx`: configurable homepage and product detail load scenario.
- `docs/`: test cases, algorithms, execution guide, results log template, and final specification.

## Requirements

- Java 17+, Maven 3.9+, Chrome or Firefox.
- Sporty Shoes app running in a dedicated test environment, with at least one product.
- JMeter 5.6+ for load testing; Postman 10+ (or Newman) for collection execution.
- UI hooks documented in `docs/test-cases-and-algorithms.md`.

## Run the sample application

```bash
mvn spring-boot:run
```

Open `http://localhost:8080`. The demo login is `demo@sporty.test` / `DemoPass123!`. Registration accepts synthetic emails. Product data resets when the process restarts.

## Run the QA suite

```bash
mvn test
```

Headless Chrome is the default. Choose Firefox or visible Chrome with `-Dbrowser=firefox` or `-Dheadless=false`. For authenticated checks, pass a seeded test account as `-Dtest.username=... -Dtest.password=...`. Do not put real credentials in source control. Maven Surefire writes results under `target/surefire-reports/`.

The suite starts an embedded random-port copy of the sample application for API and UI tests. Headless Chrome is default; Selenium Manager resolves the matching driver. Postman: import the JSON files from `postman/`, select the local environment, set `baseUrl` to `http://localhost:8080`, start the app, then run the collection. CLI alternative: `newman run postman/Sporty-Shoes-API.postman_collection.json -e postman/local.postman_environment.json`.

JMeter GUI: open `jmeter/sporty-shoes-load.jmx`, configure `base_url`, `product_path`, `users`, `ramp_seconds`, and `loops`, then run. CLI example:

```bash
jmeter -n -t jmeter/sporty-shoes-load.jmx -Jbase_url=http://localhost:8080 -Jproduct_path=/products/1 -Jusers=10 -Jramp_seconds=30 -Jloops=5 -l results.jtl -e -o jmeter-report
```

The JMeter plan targets `http://localhost:8080` by default. Start the sample app before running it. Do not use the JMeter plan against Adidas or another third-party production site.

## Quality status

See `docs/results-log.md` for the latest test run. The app intentionally uses volatile in-memory storage, demo-only authentication, and is suitable for local QA practice only.
