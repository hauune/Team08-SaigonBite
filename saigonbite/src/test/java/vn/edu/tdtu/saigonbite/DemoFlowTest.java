package vn.edu.tdtu.saigonbite;

import static org.junit.jupiter.api.Assertions.*;
import static vn.edu.tdtu.saigonbite.application.DemoService.*;
import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Path;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import vn.edu.tdtu.saigonbite.application.DemoService;
import vn.edu.tdtu.saigonbite.domain.*;
import vn.edu.tdtu.saigonbite.persistence.Store;

class DemoFlowTest {
  @TempDir Path temp;
  Store db;
  DemoService s;

  @BeforeEach
  void start() throws Exception {
    db = new Store(temp.resolve("test.db").toString());
    s = new DemoService(db, new ObjectMapper());
  }

  String key() {
    return UUID.randomUUID().toString();
  }

  Cart cart(Long order, long version) {
    return new Cart(
        1,
        new TreeMap<>(Map.of(1L, 1)),
        "Test customer",
        "0901234567",
        "Test address",
        10.7800,
        106.7050,
        "",
        order,
        version);
  }

  long order(String user, String method) {
    String q = s.quote(user, cart(null, 0));
    s.simulate(user, q, method, "SUCCESS");
    return s.accept(user, q, key());
  }

  Map<String, Object> row(String table, long id) {
    return db.read(c -> one(c, "select * from " + table + " where id=?", id));
  }

  void ready(long id) {
    long v = 0;
    for (String a : List.of("CONFIRM", "PREPARE", "READY", "ASSIGN"))
      s.orderAction("kitchen", id, v++, a, "", key());
  }

  @Test
  void district7KitchenIsAddedToExistingDatabaseAndStaysHubScoped() throws Exception {
    long district1 = order("local", "COD");
    db.write(c -> exec(c, "delete from accounts where username=?", "kitchen7"));
    Store reopened = new Store(temp.resolve("test.db").toString());
    DemoService service = new DemoService(reopened, new ObjectMapper());
    var kitchen7 = service.account("kitchen7");
    assertEquals(2, n(kitchen7, "hub_id"));
    assertTrue(
        new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder()
            .matches("Demo123!", s(kitchen7, "password_hash")));
    String hash = s(kitchen7, "password_hash");
    new Store(temp.resolve("test.db").toString());
    assertEquals(hash, s(service.account("kitchen7"), "password_hash"));
    assertFalse(row("orders", district1).isEmpty());
    var offering = db.read(c -> one(c, "select id from offerings where hub_id=2 limit 1"));
    Cart district7Cart =
        new Cart(
            2,
            Map.of(n(offering, "id"), 1),
            "D7 Fixture",
            "0901234567",
            "Synthetic District 7 address",
            10.7340,
            106.7240,
            "",
            null,
            0);
    String quote = service.quote("local", district7Cart);
    service.simulate("local", quote, "COD", "SUCCESS");
    long district7 = service.accept("local", quote, key());
    assertThrows(
        IllegalArgumentException.class,
        () -> service.orderAction("kitchen", district7, 0, "CONFIRM", "", key()));
    assertThrows(
        IllegalArgumentException.class,
        () -> service.orderAction("kitchen7", district1, 0, "CONFIRM", "", key()));
    service.orderAction("kitchen7", district7, 0, "CONFIRM", "", key());
    assertEquals("CONFIRMED", s(row("orders", district7), "status"));
  }

  @Test
  void failedAcceptanceRollsBackEveryBusinessWrite() {
    String quote = s.quote("local", cart(null, 0));
    s.simulate("local", quote, "COD", "SUCCESS");
    db.write(
        c ->
            exec(
                c,
                "CREATE TRIGGER reject_history BEFORE INSERT ON history "
                    + "BEGIN SELECT RAISE(ABORT, 'Injected save failure'); END"));
    assertThrows(IllegalStateException.class, () -> s.accept("local", quote, key()));
    for (String table :
        List.of("orders", "payments", "order_lines", "history", "operation_results")) {
      assertEquals(0, db.read(c -> rows(c, "select * from " + table).size()).intValue(), table);
    }
    assertEquals(
        "OPEN",
        db.read(c -> one(c, "select status from quotations where id=?", quote).get("status")));
  }

  @Test
  void checkoutIsIdempotentAndOwned() {
    String q = s.quote("local", cart(null, 0));
    s.simulate("local", q, "COD", "SUCCESS");
    String k = key();
    long id = s.accept("local", q, k);
    assertEquals(id, s.accept("local", q, k));
    assertEquals(1, db.read(c -> rows(c, "select * from orders").size()).intValue());
    assertThrows(IllegalArgumentException.class, () -> s.accept("tourist", q, key()));
  }

  @Test
  void invalidPaymentAndDistanceAreRefused() {
    String q = s.quote("local", cart(null, 0));
    assertThrows(IllegalArgumentException.class, () -> s.simulate("local", q, "VISA", "SUCCESS"));
    s.simulate("local", q, "MOMO", "FAILED");
    assertThrows(IllegalArgumentException.class, () -> s.accept("local", q, key()));
    assertThrows(
        IllegalArgumentException.class,
        () -> s.quote("local", new Cart(1, Map.of(1L, 1), "A", "1", "far", 0, 0, "", null, 0)));
  }

  @Test
  void prepaidCancellationCreatesOnlyOneRefundAndCompletionCannotRepeat() {
    long id = order("local", "MOMO");
    String k = key();
    s.orderAction("local", id, 0, "CANCEL", "Changed plans", k);
    s.orderAction("local", id, 0, "CANCEL", "Changed plans", k);
    assertEquals("CANCELLED", row("orders", id).get("status"));
    assertEquals(1, db.read(c -> rows(c, "select * from refunds").size()).intValue());
    s.refund("office", 1, "APPROVE", key());
    s.refund("office", 1, "FAILED", key());
    String done = key();
    s.refund("office", 1, "SUCCESS", done);
    s.refund("office", 1, "SUCCESS", done);
    assertEquals(n(row("payments", 1), "amount"), n(row("payments", 1), "refunded"));
  }

  @Test
  void staleEditAndDifferentPrepaidTotalCannotSave() {
    long id = order("local", "COD");
    String q = s.quote("local", cart(id, 0));
    s.orderAction("kitchen", id, 0, "CONFIRM", "", key());
    assertThrows(IllegalArgumentException.class, () -> s.accept("local", q, key()));
    assertEquals("CONFIRMED", s(row("orders", id), "status"));
    long prepaid = order("local", "MOMO");
    Cart original = cart(prepaid, 0);
    assertThrows(
        IllegalArgumentException.class,
        () ->
            s.quote(
                "local",
                new Cart(
                    1,
                    Map.of(1L, 2),
                    original.recipient(),
                    original.phone(),
                    original.address(),
                    original.latitude(),
                    original.longitude(),
                    "",
                    prepaid,
                    0)));
  }

  @Test
  void successfulCodDeliveryCollectsExactlyOnce() {
    long id = order("local", "COD");
    ready(id);
    s.delivery("shipper", 1, 0, 3, "PICKUP", "", "", null, key());
    long amount = n(row("payments", 1), "amount");
    assertThrows(
        IllegalArgumentException.class,
        () -> s.delivery("shipper", 1, 1, 4, "DELIVERED", "", "", amount - 1, key()));
    String k = key();
    s.delivery("shipper", 1, 1, 4, "DELIVERED", "", "", amount, k);
    s.delivery("shipper", 1, 1, 4, "DELIVERED", "", "", amount, k);
    assertEquals(1, db.read(c -> rows(c, "select * from cash_collections").size()).intValue());
    assertEquals("PAID", s(row("payments", 1), "status"));
    s.handover("kitchen", key());
    assertTrue(n(row("cash_collections", 1), "handover_id") > 0);
  }

  @Test
  void unreachableFailureNeedsTimeSpan() {
    long id = order("local", "COD");
    ready(id);
    s.delivery("shipper", 1, 0, 3, "PICKUP", "", "", null, key());
    for (int i = 0; i < 3; i++) s.contact("shipper", 1);
    assertThrows(
        IllegalArgumentException.class,
        () ->
            s.delivery(
                "shipper", 1, 1, 4, "FAILED", "CUSTOMER_UNREACHABLE", "No answer", null, key()));
    assertEquals("IN_TRANSIT", s(row("jobs", 1), "status"));
  }

  @Test
  void archivedBrandBlocksNewOrderingAndPreservesExistingOrder() {
    long id = order("local", "COD");
    s.brand("admin", 1, 0, "", "", "ARCHIVE", key());
    assertEquals("ARCHIVED", s(row("items", 1), "status"));
    assertEquals("PLACED", s(row("orders", id), "status"));
    assertThrows(
        IllegalArgumentException.class,
        () -> s.orderAction("kitchen", id, 0, "CONFIRM", "", key()));
    assertThrows(IllegalArgumentException.class, () -> s.quote("local", cart(null, 0)));
  }

  @Test
  void reportIsOwnedFrozenAndHasNADenominators() {
    String id = s.report("manager", "DELIVERY", null, LocalDate.now(), LocalDate.now());
    String csv = s.csv("manager", id);
    assertTrue(csv.contains("N/A"));
    order("local", "COD");
    assertEquals(csv, s.csv("manager", id));
    assertThrows(IllegalArgumentException.class, () -> s.csv("local", id));
  }

  @Test
  void concurrentCapacityLimitAllowsOneLastOrder() throws Exception {
    db.write(
        c -> {
          exec(c, "update hubs set capacity=1 where id=1");
          return null;
        });
    String q1 = s.quote("local", cart(null, 0)), q2 = s.quote("tourist", cart(null, 0));
    s.simulate("local", q1, "COD", "SUCCESS");
    s.simulate("tourist", q2, "COD", "SUCCESS");
    try (var pool = Executors.newFixedThreadPool(2)) {
      var tasks =
          List.<Callable<Boolean>>of(
              () -> {
                try {
                  s.accept("local", q1, key());
                  return true;
                } catch (IllegalArgumentException e) {
                  return false;
                }
              },
              () -> {
                try {
                  s.accept("tourist", q2, key());
                  return true;
                } catch (IllegalArgumentException e) {
                  return false;
                }
              });
      long successes = 0;
      for (var f : pool.invokeAll(tasks)) if (f.get()) successes++;
      assertEquals(1, successes);
    }
    assertEquals(1, db.read(c -> rows(c, "select * from orders").size()).intValue());
  }
}
