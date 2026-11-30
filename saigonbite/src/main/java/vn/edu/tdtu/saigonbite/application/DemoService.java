package vn.edu.tdtu.saigonbite.application;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.*;
import java.sql.Connection;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import vn.edu.tdtu.saigonbite.domain.*;
import vn.edu.tdtu.saigonbite.persistence.Store;

/** Compatibility API. MVC controllers call the individual use-case services directly. */
@Service
public class DemoService extends ApplicationSupport {
  private final PricingService pricingService;
  private final CheckoutService checkoutService;
  private final DeliveryService deliveryService;
  private final BrandManagementService brandManagementService;
  private final MenuItemManagementService menuItemManagementService;
  private final RefundService refundService;
  private final CashHandoverService cashHandoverService;
  private final ReportingService reportingService;
  private final OrderModificationService orderModificationService;
  private final KitchenOrderService kitchenOrderService;

  public DemoService(Store db, ObjectMapper json) {
    super(db, json);
    pricingService = new PricingService(db, json);
    checkoutService = new CheckoutService(db, json, pricingService);
    deliveryService = new DeliveryService(db, json);
    brandManagementService = new BrandManagementService(db, json);
    menuItemManagementService = new MenuItemManagementService(db, json);
    refundService = new RefundService(db, json);
    cashHandoverService = new CashHandoverService(db, json);
    reportingService = new ReportingService(db, json);
    orderModificationService = new OrderModificationService(db, json);
    kitchenOrderService = new KitchenOrderService(db, json);
  }

  public Quote calculate(Connection c, Cart cart) throws Exception {
    return pricingService.calculate(c, cart);
  }

  public static long percent(long amount, long percent) {
    return PricingService.percent(amount, percent);
  }

  public static double distance(double lat1, double lon1, double lat2, double lon2) {
    return PricingService.distance(lat1, lon1, lat2, lon2);
  }

  public String quote(String user, Cart cart) {
    return checkoutService.quote(user, cart);
  }

  public Map<String, Object> quotation(String user, String id) {
    return checkoutService.quotation(user, id);
  }

  public void simulate(String user, String id, String method, String outcome) {
    checkoutService.simulate(user, id, method, outcome);
  }

  public long accept(String user, String id, String key) {
    return checkoutService.accept(user, id, key);
  }

  public void delivery(
      String user,
      long jid,
      long jv,
      long ov,
      String command,
      String reason,
      String notes,
      Long collected,
      String key) {
    deliveryService.delivery(user, jid, jv, ov, command, reason, notes, collected, key);
  }

  public void contact(String user, long jid) {
    deliveryService.contact(user, jid);
  }

  public void brand(
      String user,
      long id,
      long version,
      String name,
      String description,
      String command,
      String key) {
    brandManagementService.brand(user, id, version, name, description, command, key);
  }

  public void item(
      String user,
      long id,
      long version,
      long brand,
      String name,
      String description,
      long price,
      List<Long> hubs,
      String command,
      String key) {
    menuItemManagementService.item(
        user, id, version, brand, name, description, price, hubs, command, key);
  }

  public void refund(String user, long id, String outcome, String key) {
    refundService.refund(user, id, outcome, key);
  }

  public void handover(String user, String key) {
    cashHandoverService.handover(user, key);
  }

  public String report(String user, String type, Long hub, LocalDate start, LocalDate end) {
    return reportingService.report(user, type, hub, start, end);
  }

  public Map<String, Object> snapshot(String user, String id) {
    return reportingService.snapshot(user, id);
  }

  public String csv(String user, String id) {
    return reportingService.csv(user, id);
  }

  public void orderAction(
      String user, long id, long version, String command, String reason, String key) {
    if ("CANCEL".equals(command))
      orderModificationService.cancelOrder(user, id, version, command, reason, key);
    else kitchenOrderService.decideOrder(user, id, version, command, reason, key);
  }
}
