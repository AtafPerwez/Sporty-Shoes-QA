# Sporty Shoes QA Capstone

Automation framework for the Sporty Shoes e-commerce workflow: Selenium WebDriver + JUnit 5 UI checks, REST API contract checks, a JMeter load plan, and a Postman collection.

## Project boundary

The original Sporty Shoes application was not included in the supplied workspace, and no running instance was available. This repository therefore contains the testing layer and documented integration contract; it does not claim that the app-specific tests have passed against a real deployment. Set the target URL and implement/map the test hooks below in the provided app before execution. The API routes are the requested `/api/products` and `/api/users`.

## Contents

- `src/test/java`: Selenium UI smoke coverage and REST API contract tests.
- `postman/`: importable collection and local environment.
- `jmeter/sporty-shoes-load.jmx`: configurable homepage and product detail load scenario.
- `docs/`: test cases, algorithms, execution guide, results log template, and final specification.

## Requirements

- Java 17+, Maven 3.9+, Chrome or Firefox.
- Sporty Shoes app running in a dedicated test environment, with at least one product.
- JMeter 5.6+ for load testing; Postman 10+ (or Newman) for collection execution.
- UI hooks documented in `docs/test-cases-and-algorithms.md`.

## Run

```bash
mvn test -DbaseUrl=http://localhost:8080 -DapiBaseUrl=http://localhost:8080
```

Headless Chrome is the default. Choose Firefox or visible Chrome with `-Dbrowser=firefox` or `-Dheadless=false`. For authenticated checks, pass a seeded test account as `-Dtest.username=... -Dtest.password=...`. Do not put real credentials in source control. Maven Surefire writes results under `target/surefire-reports/`.

Postman: import the JSON files from `postman/`, select the local environment, set `baseUrl`, then run the collection. CLI alternative: `newman run postman/Sporty-Shoes-API.postman_collection.json -e postman/local.postman_environment.json`.

JMeter GUI: open `jmeter/sporty-shoes-load.jmx`, configure `base_url`, `product_path`, `users`, `ramp_seconds`, and `loops`, then run. CLI example:

```bash
jmeter -n -t jmeter/sporty-shoes-load.jmx -Jbase_url=http://localhost:8080 -Jproduct_path=/products/1 -Jusers=10 -Jramp_seconds=30 -Jloops=5 -l results.jtl -e -o jmeter-report
```

Start small in a non-production environment. Record p50/p95 latency, throughput, error rate, and resource use; compare against targets agreed with the application owner. Do not run load tests against production without explicit authorization.

## Quality status

The test artifacts are prepared. Runtime validation needs the app URL/source plus Java/Maven/browser and JMeter/Postman installed. No execution results are claimed until those tests run against the target app. See `docs/FINAL-SPECIFICATION.md` for the deliverable specification and remaining integration steps.
