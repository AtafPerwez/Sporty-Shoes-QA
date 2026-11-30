# Final Specification — Sporty Shoes QA Automation Framework

**Project:** Automation Testing Capstone — Sporty Shoes Website  
**Prepared:** 30 November 2026  
**Tester / project owner:** Ataf Perwez
**Repository:** https://github.com/AtafPerwez/Sporty-Shoes-QA

## 1. Purpose and scope

This project adds a QA layer for the Sporty Shoes shopping application. It covers browser-facing page checks, API contract checks, and a repeatable load scenario for the home and product detail pages. The suite uses Selenium WebDriver, JUnit 5, REST Assured, JMeter, Postman, Maven, and Git-ready source artifacts.

The supplied workspace did not contain the original Sporty Shoes application. To make the QA work executable, this repository includes a Spring Boot demo storefront with product browsing, registration/login, profile editing, cart, checkout, order history, and the requested REST endpoints. The user-supplied Adidas URL is documented only as an external reference and is not used for API/load testing or purchase actions.

## 2. Requirements and concepts

- **Selenium WebDriver:** black-box browser automation with explicit waits, stable test IDs, and per-test browser cleanup.
- **JUnit 5:** test lifecycle, assertions, test discovery, and Maven Surefire reporting.
- **REST Assured:** API status, content type, JSON structure, and sensitive-field contract assertions.
- **JMeter:** configurable virtual users, ramp-up, repeated homepage/product-detail requests, response assertions, JTL output, and HTML reporting.
- **Postman:** portable API test collection and environment variables for the base URL.
- **QA practices:** test case IDs, synthetic accounts, repeatable setup, results log, risk-aware test environment, and defect evidence.

## 3. Deliverables

1. `src/test/java/...`: Java UI and API test code.
2. `postman/Sporty-Shoes-API.postman_collection.json` and `postman/local.postman_environment.json`.
3. `jmeter/sporty-shoes-load.jmx`.
4. `docs/test-cases-and-algorithms.md`: test cases, assumptions, and algorithms.
5. `docs/results-log.md`: execution evidence template.
6. This final specification and the root README with setup/run commands.

## 4. Endpoint specification

| Method | Path | Expected response | Key assertions |
|---|---|---|---|
| GET | `/api/products` | 200 JSON array | Non-empty seeded list; objects include `id`, `name` |
| GET | `/api/users` | 200 JSON array | Objects omit password/hash fields; endpoint should be admin-protected in production |

The local demo also provides registration, login, profile, cart, checkout, and order-history API routes used by the sample UI tests. Data lives in memory and resets when the app restarts.

The application owner must implement or confirm these routes and response fields. Tests intentionally do not prescribe backend language or persistence design because source code was not supplied.

## 5. Execution process

1. Start the local sample app with `mvn spring-boot:run`.
2. Run `mvn test`; inspect `target/surefire-reports/` for service, API, and Selenium results.
3. Import and run the Postman collection against the local app; save the collection-run result.
4. Run JMeter against `localhost` with a small user count; save JTL and HTML report.
5. Record versions, commands, results, and defects in `docs/results-log.md`.
6. The public repository is https://github.com/AtafPerwez/Sporty-Shoes-QA.

## 6. Acceptance criteria and status

The local demo acceptance run is complete: 11 active Maven tests passed (5 unit, 3 API, 3 Selenium), all 8 Newman assertions passed, and the 4-request JMeter smoke run had no errors. Four Adidas reference tests remain skipped because the third-party storefront is not the project-under-test; the browser observation does not represent QA certification of Adidas. The recorded local load run is a script smoke check, not a capacity benchmark.

## 7. Security and quality considerations

The users-list API can expose personal information. Restrict it to administrators, use least-privilege fields, avoid returning credentials/hashes, and test unauthorized access. Keep synthetic account credentials in local properties or a secret store. Execute load tests only on authorized non-production infrastructure and ramp up gradually.

## 8. Enhancement ideas and unique selling points

- Add checkout/order history integration tests that verify cart clearing and generated order persistence.
- Add accessibility checks, responsive viewport coverage, and cross-browser CI runs.
- Add API schema validation, negative/authorization cases, and database-level service tests once source is available.
- Establish performance SLOs and trend p95 latency across builds; add regression gates.
- **USPs:** combines UI, API, and load testing in one versionable project; parameterized environments reduce machine-specific setup; reusable Postman/JMeter artifacts make results accessible to QA and developers; security-aware user endpoint assertions protect against credential leakage.

## 9. Conclusion

The repository supplies an executable Sporty Shoes demo and a repeatable quality suite, with test design, algorithms, execution steps, and actual run results documented. The requested endpoints and storefront user journey are covered locally. Connecting the suite to the original production application would require its source or an authorized test deployment; the included demo provides a complete, reviewable capstone in the meantime.
