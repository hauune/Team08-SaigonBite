package vn.edu.tdtu.saigonbite.persistence;

import vn.edu.tdtu.saigonbite.persistence.repository.*;

/** Stateless SQLite adapters; transactions remain owned by the application services. */
public final class Repositories {
  public final AccountRepository accountRepository = new SqliteAccountRepository();
  public final AuditRepository auditRepository = new SqliteAuditRepository();
  public final OrderHistoryRepository orderHistoryRepository = new SqliteOrderHistoryRepository();
  public final OrderRepository orderRepository = new SqliteOrderRepository();
  public final DeliveryJobRepository deliveryJobRepository = new SqliteDeliveryJobRepository();
  public final OperationResultRepository operationResultRepository =
      new SqliteOperationResultRepository();
  public final HubRepository hubRepository = new SqliteHubRepository();
  public final HubOfferingRepository hubOfferingRepository = new SqliteHubOfferingRepository();
  public final VoucherRepository voucherRepository = new SqliteVoucherRepository();
  public final VoucherUsageRepository voucherUsageRepository = new SqliteVoucherUsageRepository();
  public final PaymentRepository paymentRepository = new SqlitePaymentRepository();
  public final CheckoutQuotationRepository checkoutQuotationRepository =
      new SqliteCheckoutQuotationRepository();
  public final OrderLineRepository orderLineRepository = new SqliteOrderLineRepository();
  public final RefundRequestRepository refundRequestRepository =
      new SqliteRefundRequestRepository();
  public final ContactAttemptRepository contactAttemptRepository =
      new SqliteContactAttemptRepository();
  public final CashCollectionRepository cashCollectionRepository =
      new SqliteCashCollectionRepository();
  public final BrandRepository brandRepository = new SqliteBrandRepository();
  public final MenuItemRepository menuItemRepository = new SqliteMenuItemRepository();
  public final RefundAttemptRepository refundAttemptRepository =
      new SqliteRefundAttemptRepository();
  public final CashHandoverRepository cashHandoverRepository = new SqliteCashHandoverRepository();
  public final ReportQueryRepository reportQueryRepository = new SqliteReportQueryRepository();
  public final ReportSnapshotRepository reportSnapshotRepository =
      new SqliteReportSnapshotRepository();
}
