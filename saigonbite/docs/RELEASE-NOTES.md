# Version 0.2.0 — Part 3 refactoring

Prepared 30 November 2026. A local version number is not proof of a published GitHub release.

- Split the combined MVC controller into controllers for ordering, cancellation, kitchen, delivery, brands, items, reports and supporting operations.
- Split the combined service into use-case services and shared permission/transaction support.
- Moved use-case SQL into repository interfaces and SQLite adapters. Transaction boundaries are unchanged.
- Moved checkout/report value structures into the domain package.
- Preserved the current interface, District 7 kitchen and supplied project logo.
- Added HTTP-to-database acceptance coverage across all six selected use cases and a rollback test with an injected save failure.
- Updated implementation mapping and final implementation diagrams.

Repository: https://github.com/hauune/Team08-SaigonBite. Release target: v0.2.0. Publication is verified separately from the local build. Individual team commits, signatures, lecturer feedback and eLearning submission are not inferred from this AI-assisted work.
