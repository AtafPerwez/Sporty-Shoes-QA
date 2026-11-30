# Execution results log

Use one entry per run. At project handoff, record actual output and links to reports. No test run against the Sporty Shoes application is recorded yet because its source/URL was not supplied.

| Date/time | Build/commit | Environment | Suite/command | Passed | Failed | Evidence / defects |
|---|---|---|---|---:|---:|---|
| 2026-11-30 | n/a (public site observation) | Adidas India production storefront | Browser read-only check: home, `/shoes`, `/handball-spezial-shoes/IF7087.html`, `/account-login`, `/cart` | 4 routes rendered | 1 finding | Home/catalog/product/login route observed. `/cart` displayed only support/footer content in this browser session. No account or purchase actions. |
| 2026-11-30 | working tree | Adidas India production storefront | `mvn -DbaseUrl=https://www.adidas.co.in -Dtest=AdidasStorefrontTest test` | 0 | 1 failed, 3 errors | Selenium/Chrome compiled and launched; automated browser received generic `adidas` title instead of the page content visible in the interactive browser, causing 3 title/navigation timeouts. Login route lacked expected login link. See `target/surefire-reports/` locally. |
| 2026-11-30 | working tree | Local Spring Boot demo app, Java 21, Maven, headless Chrome 157 | `SE_CACHE_PATH=/tmp/sporty-selenium-cache mvn -Dmaven.repo.local=/tmp/sporty-maven-cache clean test` | 11 passed; 4 skipped | 0 | 5 service unit tests, 3 API integration tests, and 3 Selenium browser tests passed. Four Adidas production-reference tests are disabled/skipped. Surefire reports: `target/surefire-reports/`. |
| 2026-11-30 | working tree | Local demo app at `http://localhost:8082` | Newman: `npx newman run postman/Sporty-Shoes-API.postman_collection.json -e postman/local.postman_environment.json --env-var baseUrl=http://localhost:8082` | 8 assertions | 0 | 2 requests passed: product list and safe user list. Average 23 ms (8–39 ms). No credentials were returned by the users endpoint. |
| 2026-11-30 | working tree | Local demo app at `http://localhost:8082` | JMeter: `-Jusers=2 -Jramp_seconds=1 -Jloops=1` | 4 requests | 0 | Homepage + product detail, HTTP 200. Average 67 ms (38–94 ms), 2.1 requests/s. Small smoke profile only; not a capacity benchmark. JTL: `/tmp/sporty-shoes-load.jtl`. |

## Run notes template

- Base URL/API URL: `http://localhost:8082` (local demo app)
- Test data/account: synthetic in-memory accounts; demo account `demo@sporty.test` / `DemoPass123!`
- Browser/JDK/Maven/JMeter versions: Chrome 157, Java 21, Maven (project compiles for Java 17), JMeter 5.6+
- Command and run duration: see run rows above; Maven test suites completed successfully.
- UI/API result summary: 3 browser scenarios, 3 API integration tests, 5 service unit tests, and 8 Newman assertions passed.
- Load profile and p50/p95/throughput/error rate: 2 threads, 1 loop, 4 requests; avg 67 ms, min 38 ms, max 94 ms, about 2.1 req/s, 0% errors. Sample is too small to derive meaningful percentile/capacity conclusions.
- Failures/defect references: none in local demo suites. Adidas external checks are skipped; earlier headless attempts differed from the interactive production site and are recorded below.
- Report paths: `target/surefire-reports/`; `/tmp/sporty-shoes-load.jtl` (JMeter); Newman summary captured in this log.

## Local demo run summary

The completed project includes a small Spring Boot storefront because the original capstone application source was unavailable. On 2026-11-30, all 11 active Maven tests passed: 5 unit, 3 API, and 3 Selenium tests. Four production Adidas reference checks were skipped. Newman passed 8 of 8 assertions across the two required endpoints. A two-user, one-loop JMeter smoke profile made 4 successful HTTP requests (0 errors, mean 67 ms). These measurements validate the scripts and local routes; they do not establish production capacity.

## Public storefront observation

On 2026-11-30, the interactive browser showed the Adidas India home, shoe catalog, Handball Spezial product (`IF7087.html`) with INR price, and login route. The `/cart` route showed only support/footer content. This is a browser observation, not an assertion about all sessions or regions. Selenium/Chrome headless automation did not receive the same rendered content: 3 of 4 tests timed out on generic page titles; the login-route assertion failed. No load, API, account, or checkout tests were run against Adidas.
