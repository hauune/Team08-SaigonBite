# SaigonBite — Team08 localhost demo

Runnable implementation of the six selected use cases. Java 21+, Spring Boot MVC, Thymeleaf, Bootstrap and a persistent SQLite file. All online payments/refunds are simulations. The application listens only on `127.0.0.1:8080`.

## Start

Open this `saigonbite` folder in VS Code. The included packaged application can be started by double-clicking **Run-Demo.cmd**, or in the VS Code terminal:

```powershell
java -jar target/saigonbite-0.2.0.jar
```

Use a Java 21+ installation. On the current machine Java 22 is at `C:/Program Files/Java/jdk-22/bin/java.exe`; the launcher recognises it automatically. Visit **http://localhost:8080**. Stop the app with Ctrl+C in its terminal. Do not run two copies on port 8080.

To rebuild after editing source, run `./Build.ps1` in PowerShell, or `mvn package` with Maven installed. First build needs internet to download Maven/dependencies. `./Build.ps1 -TestsOnly` runs the automated checks. The script uses relative launcher paths because Windows Java can mishandle Unicode folder names in Maven's batch launcher.

Bootstrap is packaged as a WebJar: no external CDN is needed at runtime. SQLite data is in `data/saigonbite.db`, relative to the project directory. Restarting retains it. Set `SAIGONBITE_DB` to a different file to create an isolated demo workspace; never overwrite an existing database just to reset a demonstration.

## Accounts

All seeded accounts use password **Demo123!**. These are synthetic local demo identities.

| Username | Workspace |
|---|---|
| local | Local customer; COD, MoMo, VietQR |
| tourist | Tourist customer; COD, Visa, Mastercard |
| kitchen | District 1 kitchen; decisions, preparation, assignment and cash receipt |
| kitchen7 | District 7 kitchen; same actions, limited to District 7 orders |
| shipper | Bao's assigned delivery jobs |
| admin | Brands, menu items, hub availability and recent audit |
| manager | Sales, workload, delivery reports and CSV |
| office | Cancellation/rejection refund approval and simulated execution |

## Demonstration path

1. Sign in as **local**. Select District 1, set a quantity and use the supplied synthetic delivery coordinates. Try `WELCOME10` or `SAIGON20`, or leave the voucher empty. Review a server-calculated quotation, select COD and save the selection, then place the order.
2. While the order is Placed, use **Edit order** to quote a replacement basket or cancel with a reason. Paid-online edits must preserve the original total. Changing availability or versions between quotation/review and submission is refused.
3. Sign out, sign in as **kitchen**. Confirm the whole order, start preparation, mark Ready and assign to Bao. Rejection requires a reason; unavailable/archived items block confirmation. Existing order names/prices remain snapshots.
4. Sign in as **shipper**. Confirm pickup, then record delivery. For COD, enter exactly the full amount. For online-paid orders leave cash empty. Failure requires a reason/notes and no cash. CUSTOMER_UNREACHABLE also requires three actual unsuccessful contacts spanning ten minutes after pickup; the UI does not fabricate timestamps.
5. **kitchen** can confirm full cash receipt for Bao's held collections at District 1. A collection cannot be handed over twice.
6. **admin** can create/update/archive brands and items. Brand archival cascades to its active items. Name comparisons ignore case/outer spaces and include archived names. Item brand stays fixed and one item price applies across hubs.
7. **manager** generates each report and downloads CSV. Workload ignores dates; sales excludes fees and shows refunds separately; delivery uses final outcomes and valid successful durations. CSV exports frozen snapshot values, not a new calculation.
8. Place a separate MoMo/VietQR order and cancel/reject it. **office** approves its Pending full-refund request, simulates a failed attempt, then retries successfully. Completion cannot refund the payment twice.

## Architecture and current limits

- Version 0.2.0 uses separate use-case controllers and application services, domain records, repository interfaces and SQLite adapters. Services retain atomic transactions through Store. DemoService remains a compatibility facade. See [implementation mapping](docs/IMPLEMENTATION.md) and [current diagrams](docs/models/).
- SQLite schema is an executable subset/consolidation of the overview ERD. Monetary amounts use whole-VND INTEGERs in this implementation, while calculations use BigDecimal rounding for percentage discounts. The overview ERD's decimal-TEXT storage is not the current physical migration. This difference is intentional and must be reconciled in the final database documentation.
- Seeded roles/profiles are consolidated in `accounts`; accounts are not editable through the UI. Assignment uses the single seeded shipper; kitchen is assigned to District 1; kitchen7 is assigned to District 7. The kitchen7 account is added on startup to existing databases without clearing orders. `DeliveryFailureReason` currently offers CUSTOMER_UNREACHABLE and OTHER.
- Supporting features still deferred: registration/profile/saved-address maintenance, complaint-based partial refunds, contact voiding, hub/voucher/account maintenance, dedicated kitchen availability controls, snapshot removal, archive administration and a shipper-proposed cash-handover workflow. Current cash receipt is a staff-confirmed full handover. The demo supports only order cancellation/rejection full refunds.
- No real payment gateway, SMS, routing provider, GPS tracking or payment credentials. Coordinates use straight-line Haversine distance. Menu photos are not supplied; the UI uses local visual markers.
- Error pages explain refusals but do not yet retain every invalid form entry. Report snapshots remain available under their original saved entries after generation errors. Typed DTO validation, broader administrative controls and more detailed per-entity audit payloads remain refinement work.
- Do not describe this as the entire case-study system or claim every planned test has run. CRC work remains deferred. No workbook dates, team contributions or Git history have been manufactured.

## Verification

Automated test source is in `src/test/java`. Build output and the precise current pass/fail counts are in `target/surefire-reports`. Tests use disposable isolated SQLite files, not the running demo database. `docs/VERIFICATION.md` records the final checks performed in this session.

Dependency references: [Spring Boot requirements](https://docs.spring.io/spring-boot/3.5/system-requirements.html), [SQLite JDBC](https://github.com/xerial/sqlite-jdbc). Versions are pinned in `pom.xml`.


