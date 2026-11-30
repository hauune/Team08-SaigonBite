# Verification — 22 November 2026

These are actual checks from this build session, not the complete planned workbook test suite.

## Automated checks

13 tests passed, 0 failures, 0 errors, 0 skipped. Evidence: `target/surefire-reports`.

Business tests (`DemoFlowTest`, 9):

- Checkout retry returns one order; another customer cannot accept its quotation.
- Invalid payment eligibility, failed online simulation and out-of-range delivery are refused.
- Prepaid cancellation creates one refund; failed simulation can retry; completion cannot refund twice.
- Stale order edits and changed-total prepaid edits are refused.
- COD delivery requires the exact amount and creates one collection; handover is recorded once.
- Three rapid contacts do not satisfy the ten-minute unreachable rule.
- Brand archival preserves an accepted order and blocks new ordering/confirmation of archived items.
- Report export is owned, frozen and displays N/A for zero denominators.
- Two concurrent checkout attempts competing for the final capacity slot yield one accepted order.

Web tests (`PageTest`, 4):

- Login and all seven seeded account workspaces render successfully.
- Unauthenticated access redirects to login; missing CSRF protection on a mutation is refused.
- Quotation and report result templates render from real service data.
- Customer edit, kitchen queue and shipper pages render with populated orders/jobs.

## Manual browser check

- Opened localhost login, signed in as the synthetic local customer.
- Selected one menu quantity, generated a quotation, selected COD and placed an order.
- Confirmed the UI showed Order #1 saved with PLACED / COD PENDING.
- Inspected the rendered customer layout and saved `customer-demo.jpg`.

The browser check created synthetic demo Order #1 in the running local database. It has not been removed. Automated tests used separate temporary databases.

## Build and operational checks

- Compiled and packaged the executable Spring Boot application with installed Java 22; source target is Java 21.
- Resolved dependencies through Maven 3.9.9, including local Bootstrap assets.
- Confirmed local server startup at 127.0.0.1:8080.
- Formatted Java source and repackaged the application after the passing tests; formatting made no intended semantic changes.

## Limits of this evidence

The remaining supporting functions and final UML-to-code alignment described in README are not complete. No claim is made that every planned workbook test has passed. The first executable demo intentionally consolidates several classes and tables; final report diagrams must be reconciled with the eventual implementation. No video, cloud upload, Git commits or teammate contributions were fabricated.

## 23 November 2026 update
Added kitchen7 for District 7 on fresh and existing databases. Package build passed: 14 tests, zero failures or errors. Regression checks cover upgrade preservation, repeated startup, password, cross-hub refusal, District 7 confirmation and unauthenticated logo access. Existing 22 November evidence remains historical.


## 30 November 2026 — version 0.2.0

Extracted individual MVC controllers, application services, domain records and SQLite repository interfaces/adapters. The original normal database was not reset. Built version 0.2.0 with 16 tests passing, no failures/errors/skips. Added one full six-use-case MVC scenario and an injected save-failure rollback test. Current architecture/mapping is documented in IMPLEMENTATION.md and docs/models. Historical entries above describe earlier builds.

Remote repository: https://github.com/hauune/Team08-SaigonBite. Release page: https://github.com/hauune/Team08-SaigonBite/releases/tag/v0.2.0. No eLearning upload is performed; the student will handle official submission.
Version 0.2.0 packaged smoke check: server started on port 18080 with a separate SQLite database. Eight real logins, independent sessions, District 7 label, public logo and unauthenticated redirect all passed. Temporary review server was stopped.
