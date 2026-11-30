# Team08 — SaigonBite

Requirements Analysis and Design, Sem01_2627.

A local food-delivery demonstration built with Java 21+, Spring Boot MVC, Thymeleaf, Bootstrap and SQLite. Online payments and refunds are simulated.

## Run the application

### First run from source code

Open the **saigonbite** folder in VS Code. Open **Terminal → New Terminal** and check that the terminal is in the folder containing `pom.xml`, `Build.ps1` and `Run-Demo.cmd`.

Build the application:

```powershell
.\Build.ps1
```

The first build requires internet access. After **BUILD SUCCESS**, start the application:

```powershell
.\Run-Demo.cmd
```

Open **http://localhost:8080** in your browser. Keep the terminal open while using the application.

### Run next time

From the same `saigonbite` folder, run:

```powershell
.\Run-Demo.cmd
```

You only need to rebuild after changing the Java source code.

Alternatively, double-click **Run-Demo.cmd** in Windows File Explorer. Opening it in the VS Code editor displays its contents without running it.

### Using the executable release

Download **SaigonBite-v0.2.0.zip** from the release page and extract it. The executable JAR is included, so you can run `.\Run-Demo.cmd` immediately.

### Stop the application

Press **Ctrl+C** in the terminal. Stop any existing instance before starting another on port 8080.

SQLite data is saved in `saigonbite/data/saigonbite.db` and retained between runs.

## Demo accounts

All seeded accounts use password **`Demo123!`**.

| Username | Role |
|---|---|
| `local` | Local customer |
| `tourist` | Tourist customer |
| `kitchen` | District 1 kitchen |
| `kitchen7` | District 7 kitchen |
| `shipper` | Delivery shipper |
| `admin` | Brand and menu management |
| `manager` | Management reports |
| `office` | Simulated refund processing |

Use separate browser profiles or different browsers to demonstrate multiple accounts simultaneously. Ordinary tabs in one browser profile share the same login session.

## Repository contents

- `saigonbite/` — Application source, SQL schema, templates, tests and launcher.
- `saigonbite/docs/` — Implementation mapping, verification records and AI usage documentation.
- `saigonbite/docs/models/` — Implemented architecture and six use-case class diagrams for version 0.2.0.
- `design/analysis-and-design/` — Editable PlantUML sources and exported design diagrams.
- `design/original-split/` — Original split diagram exports.
- `submission-drafts/` — Report, workbook, Part 2 presentation/script and contribution-statement drafts. Check `STATUS.txt` before submission.

## Verification

Version 0.2.0 was built and checked on **30 November 2026**:

- **16 automated tests passed**, with no failures, errors or skipped tests.
- An integrated MVC/SQLite scenario covers all six main use cases.
- An injected save-failure test verifies that acceptance leaves no partial business records.
- The packaged application started using an isolated database.
- All eight demo accounts authenticated successfully.

The separate **75-case acceptance catalogue has not been fully executed**.

## Assigned ownership

| Member | Student ID | Main use cases |
|---|---|---|
| Nguyễn Trung Hậu | 523K0038 | UC3, UC14 |
| Huỳnh Lê Huy Hiển | 523K0039 | UC5, UC7 |
| Châu Gia Huy | 523K0041 | UC10, UC16 |

## Release

Current version: **0.2.0**

- [GitHub repository](https://github.com/hauune/Team08-SaigonBite)
- [Download release v0.2.0](https://github.com/hauune/Team08-SaigonBite/releases/tag/v0.2.0)

## Scope and submission status

The prototype implements the six selected main use cases. Registration, saved-address management, complaint-based partial refunds and additional administrative maintenance remain outside the executable prototype.

The final report and presentation must reflect the current implementation, verified results and documented limitations. Files in `submission-drafts/` require final review before submission.
