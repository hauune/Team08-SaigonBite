# Part 3 programming model

Revision: 30 November 2026. Version 0.2.0.

The MVC controllers now delegate to individual application services. Services own permission checks, business decisions and transactions. SQLite repository interfaces and adapters own parameterised SQL. Domain records carry checkout and report values. All acceptance writes still share one connection and one `BEGIN IMMEDIATE` transaction.

| Use case | Controller | Application service | Main persistence collaborators |
|---|---|---|---|
| UC3 Place an order | OrderController | CheckoutService, PricingService | CheckoutQuotationRepository, OrderRepository, OrderLineRepository, PaymentRepository, VoucherRepository, VoucherUsageRepository, OperationResultRepository |
| UC5 Edit/cancel | OrderController (revised quotation), OrderManagementController (cancel) | CheckoutService, OrderModificationService | OrderRepository, OrderLineRepository, PaymentRepository, RefundRequestRepository, OrderHistoryRepository |
| UC7 Confirm/reject | KitchenOrderController | KitchenOrderService | AccountRepository, OrderRepository, OrderLineRepository, OrderHistoryRepository, RefundRequestRepository |
| UC10 Deliver | DeliveryController | DeliveryService | DeliveryJobRepository, OrderRepository, PaymentRepository, CashCollectionRepository, ContactAttemptRepository |
| UC14 Catalogue | BrandController, MenuItemController | BrandManagementService, MenuItemManagementService | BrandRepository, MenuItemRepository, HubOfferingRepository, HubRepository |
| UC16 Reports | ReportController | ReportingService | ReportQueryRepository, ReportSnapshotRepository |

`HomeController` uses `DashboardService` for the shared workspace. `RefundController`/`RefundService` and `CashHandoverController`/`CashHandoverService` implement the supporting full-refund and staff-confirmed cash receipt flows. `ApplicationSupport` centralises authentication/ownership checks, audit, history and request replay. `Store` owns connections, transactions, SQL primitives and startup schema/seed data. Authentication configuration also reads accounts directly during sign-in.

`DemoService` is a compatibility facade for previous tests and integrations. It delegates to the extracted services. MVC controllers do not depend on that facade, and it contains no use-case SQL or business algorithm.

## Mapping decisions

- The earlier analysis and detailed design sources remain design history. The current implementation diagrams in `docs/models/` describe version 0.2.0. These final implementation diagrams should be used for the programming-model explanation.
- Thymeleaf views remain shared `home.html`, `quote.html` and `report.html` templates rather than one template for every proposed page. The role-specific sections and forms implement those screen responsibilities.
- `Cart`, `Line`, `Quote` and `Report` are domain records. The current implementation uses database-backed rows for other entities rather than one mutable Java class per domain class. Repository signatures use `Connection` and bound parameters and return rows or generated identifiers. They deliberately differ from the earlier conceptual entity repository signatures.
- An explicit connection is passed into every repository operation. Repositories never independently commit a business operation.
- Kitchen preparation, Ready and assignment share `KitchenOrderService` as supporting operations. They are not described as part of the UC7 decision itself.
- Payment choice and simulation share one submitted form, matching the existing prototype interaction. All online payments/refunds are simulations.
- Customer identity and staff hub come from the signed-in account, never a form-supplied identity.
- Monetary storage uses whole-VND SQLite INTEGERs. Percentage rounding uses BigDecimal HALF_UP. Coordinates use REAL; application distance uses double Haversine. Original conceptual BigDecimal/TEXT field descriptions are not the physical schema.

## Actual physical database

The authoritative physical schema is `src/main/resources/schema.sql`. It contains 21 tables:

| Domain responsibility | SQLite table(s) | Deliberate consolidation |
|---|---|---|
| Accounts, roles and customer/staff/shipper profiles | accounts | Role, customer type and hub assignment are account columns. No separate role/profile table. |
| Catalogue | hubs, brands, items, offerings | A single item price applies across offerings. Name keys preserve uniqueness including archived names. |
| Voucher and redemption history | vouchers, voucher_usage | Historical Order + Voucher pairs remain counted. At most one APPLIED voucher per order. |
| Accepted order | orders, order_lines | Recipient, address, names and prices are snapshots. Later catalogue changes do not rewrite them. |
| Payment | payments | One payment per order. Completed refund amount is retained. |
| Checkout state and replay | quotations, operation_results | JSON quotation payload; replay key is unique per account and request ID. |
| Traceability | history, audit | Status transitions and audit records are stored with business changes. |
| Delivery and contact evidence | jobs, contacts | One job per order. Contact times come from the server. |
| Cash custody | cash_collections, handovers | Full COD collection, followed by full staff-confirmed handover. |
| Refund processing | refunds, refund_attempts | Cancellation/rejection full refunds only. No complaint-based partial refund flow. |
| Reporting | report_snapshots | Saved JSON result, filters, manager and generation time. CSV reuses the saved result. |

## Remaining scope

Registration, saved addresses, complaint-based partial refunds, hub/voucher/account maintenance, contact voiding and snapshot removal are not implemented. Do not describe the prototype as the entire case-study system. The full planned acceptance catalogue is separate from the automated test suite.

## Evidence

`AcceptanceFlowTest` checks all six selected use cases through Spring MVC and SQLite, including a COD edit, hub/role refusals, pickup/delivery, saved-report export and catalogue archival preserving accepted prices. `DemoFlowTest` also injects a database failure during acceptance and verifies that no order, payment, line, history or request result partially persists. See `VERIFICATION.md` for the final run.

