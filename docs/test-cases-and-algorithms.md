# Test cases and algorithms

## Target and integration contract

The primary target is the local demo application in `src/main`. It implements the capstone flows and endpoints with in-memory data. Adidas India (`https://www.adidas.co.in/`) is only a read-only reference; no load or purchase tests are performed there.

The automation expects UI routes `/`, `/register`, `/login`, `/cart`, `/dashboard`, `/profile`, `/orders`, and `/checkout`, with product detail links reachable from the home product list. Add stable `data-testid` hooks: `product-list`, repeated `product-card`, `product-detail`, `product-name`, `registration-form`, `login-form`, `cart`, `profile-form`, `order-history`, and `checkout`. An unauthenticated protected route may redirect to a visible login form; authenticated testing should use a disposable seeded account. Extend this list as the app is provided. Prefer test IDs over CSS classes or visible copy because styling and copy change more often.

API contracts: `GET /api/products` returns HTTP 200 JSON array, non-empty in seeded test data, each product having `id` and `name`. `GET /api/users` returns HTTP 200 JSON array and never returns passwords or password hashes. The registered-user endpoint is sensitive: protect it with admin authorization in a real deployment, return only the fields needed by the assignment, and test access controls before exposing it.

## Test cases

| ID | Area | Steps / assertion | Type |
|---|---|---|---|
| UI-01 | Home/products | Open `/`; title is present; product list and at least one card render | Selenium |
| UI-02 | Product detail | Open first product from listing; detail and product name render | Selenium |
| UI-03 | Registration | Open `/register`; registration form is visible | Selenium |
| UI-04 | Login | Open `/login`; login form is visible | Selenium |
| UI-05 | Dashboard access | Open `/dashboard`; dashboard for authenticated account or login for anonymous session | Selenium |
| UI-06 | Cart | Open `/cart`; cart region renders | Selenium |
| UI-07 | Profile | Open `/profile`; profile/dashboard view or login requirement renders | Selenium |
| UI-08 | Order history | Open `/orders`; history/dashboard view or login requirement renders | Selenium |
| UI-09 | Checkout | Open `/checkout`; checkout view or login requirement renders | Selenium |
| ADI-01 | Home | Open Adidas India; assert home title and shoe catalog link | Selenium, read-only |
| ADI-02 | Catalog | Open `/shoes`; assert catalog title and at least one product detail link | Selenium, read-only |
| ADI-03 | Product detail | Open the observed Handball Spezial product page; assert title, product heading, INR price | Selenium, read-only |
| ADI-04 | Login route | Open `/account-login`; assert route/navigation is present without entering credentials | Selenium, read-only |
| ADI-05 | Cart observation | Open `/cart`; manual observation found only footer/support content, no cart UI | Observational finding |
| API-01 | Products | GET `/api/products`; assert 200, JSON, array and product identifiers/names | JUnit + Postman |
| API-02 | Users | GET `/api/users`; assert 200, JSON array, no password data | JUnit + Postman |
| PERF-01 | Home | Load `/` at configured concurrency; assert 200; inspect latency/throughput/errors | JMeter |
| PERF-02 | Product detail | Load configured product path; assert 200; inspect latency/throughput/errors | JMeter |
| FLOW-01 | Purchase (manual/extension) | Sign in, add multiple products, checkout, verify cart cleared and order appears in history | Functional acceptance |
| FLOW-02 | Account (manual/extension) | Register, sign in, edit profile, review cart and prior orders | Functional acceptance |

## Algorithms

### UI smoke

1. Read base URL and browser options from JVM properties.
2. Start WebDriver; navigate to home; wait for visible elements rather than fixed sleeps.
3. Assert the product list and product cards exist; follow a product link and assert detail content.
4. Visit registration, login, dashboard, and cart routes and assert each expected state is visible.
5. Always close WebDriver after each test. Fail with route/hook context when a wait expires.

### API contract

1. Send GET with `Accept: application/json` to each configured endpoint.
2. Assert HTTP 200 and JSON content type.
3. Parse the response and validate array shape and minimum required fields.
4. For users, reject responses containing `password` or `passwordHash` properties.

### Load test

1. Select a non-production target and set URL, product route, virtual user count, ramp-up, and loop count.
2. Each virtual user requests home and product detail in sequence on each loop.
3. Assert each response code is 200; save JTL results and HTML report.
4. Review p50/p95 response time, throughput, error percentage, and host resource metrics. Compare with a stated baseline/SLO; increase load in controlled steps.

Do not run this against Adidas: it is a public production service and the user supplied its URL only for storefront checks. A load run requires an authorized test endpoint.

## Evidence and results

Record date, build/commit, environment, browser, test command, pass/fail count, defects, and report paths in `results-log.md`. Do not mark an unrun test passed. Test user data should be synthetic and disposable.
