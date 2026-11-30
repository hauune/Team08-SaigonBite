# Team08 — SaigonBite

Requirements Analysis and Design, Sem01_2627.

Java 21+, Spring Boot MVC, Thymeleaf, Bootstrap and SQLite. Local demo only. Payments and refunds are simulated.

## Run

Open `saigonbite/` in VS Code. Run `./Build.ps1` (or `mvn package`), then `Run-Demo.cmd`. Open http://localhost:8080. If using the executable release ZIP, the built JAR is already included.

All synthetic seeded accounts use `Demo123!`: local, tourist, kitchen, kitchen7, shipper, admin, manager, office. Use independent browser profiles/sessions to demonstrate different roles concurrently. Ordinary tabs in one profile share a login session.

## Contents

- `saigonbite/`: current source, schema, templates, tests, launcher, implementation mapping and verification.
- `saigonbite/docs/models/`: final implemented architecture and six use-case implementation class diagrams for version 0.2.0.
- `design/analysis-and-design/`: editable PlantUML and exports from the report design work. Earlier intended designs are retained as history.
- `design/original-split/`: original uploaded split diagram exports.
- `submission-drafts/`: report, workbook, Part 2 presentation/script and contribution-statement drafts. Read STATUS.txt before submission.

## Current verification

Version 0.2.0 built on 30 November 2026 with 16 tests passing, zero failures/errors/skips. A six-use-case MVC/SQLite scenario and injected-save-failure rollback check are included. The packaged application started in an isolated database, and all eight real account logins passed. The 75 planned acceptance cases have not all been executed.

## Ownership

| Member | Student ID | Assigned main use cases |
|---|---|---|
| Nguyễn Trung Hậu | 523K0038 | UC3, UC14 |
| Huỳnh Lê Huy Hiển | 523K0039 | UC5, UC7 |
| Châu Gia Huy | 523K0041 | UC10, UC16 |

Implementation and preparation are AI-assisted. Assigned ownership is not a claim of personal commits, hours or signatures. See `saigonbite/docs/AI-USAGE.md`.

## Release and submission status

Local version: 0.2.0. Repository: https://github.com/hauune/Team08-SaigonBite. Release: https://github.com/hauune/Team08-SaigonBite/releases/tag/v0.2.0. eLearning submission will be performed by the student. Verify the remote release page for publication status. A local file does not establish official submission.

The final report and presentation must reflect the current implementation and documented limits. Registration, saved addresses, complaint/partial refunds and additional administrative maintenance are outside the executable prototype.
