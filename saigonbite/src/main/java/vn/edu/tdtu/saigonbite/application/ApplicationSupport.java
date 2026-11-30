package vn.edu.tdtu.saigonbite.application;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.*;
import java.sql.Connection;
import java.time.*;
import java.util.*;
import vn.edu.tdtu.saigonbite.domain.*;
import vn.edu.tdtu.saigonbite.persistence.Repositories;
import vn.edu.tdtu.saigonbite.persistence.Store;

/** Shared permission checks, atomic transaction boundary and persisted request replay. */
public abstract class ApplicationSupport {
  protected final Store db;
  protected final ObjectMapper json;
  protected final Repositories repositories = new Repositories();

  protected ApplicationSupport(Store db, ObjectMapper json) {
    this.db = db;
    this.json = json;
  }

  public String encode(Object v) throws Exception {
    return json.writeValueAsString(v);
  }

  public static long n(Map<String, Object> m, String key) {
    Object v = m.get(key);
    return v == null ? 0 : ((Number) v).longValue();
  }

  public static String s(Map<String, Object> m, String key) {
    return Objects.toString(m.get(key), "");
  }

  public static void require(boolean test, String message) {
    if (!test) throw new IllegalArgumentException(message);
  }

  public Map<String, Object> account(String user) {
    return db.read(c -> actor(c, user));
  }

  protected Map<String, Object> actor(Connection c, String user) throws Exception {
    var a = repositories.accountRepository.findActor(c, user);
    require(!a.isEmpty(), "Account unavailable.");
    return a;
  }

  protected void role(Map<String, Object> a, String... roles) {
    require(
        Arrays.asList(roles).contains(s(a, "role")), "This action is not permitted for your role.");
  }

  protected void own(Map<String, Object> a, Map<String, Object> o) {
    require(!o.isEmpty(), "Order unavailable.");
    if (s(a, "role").equals("CUSTOMER"))
      require(n(a, "id") == n(o, "customer_id"), "Order unavailable.");
    else if (s(a, "role").equals("KITCHEN"))
      require(n(a, "hub_id") == n(o, "hub_id"), "Order belongs to another hub.");
  }

  protected void audit(Connection c, long aid, String action, String details) throws Exception {
    repositories.auditRepository.writeAudit(c, aid, action, details, Instant.now().toString());
  }

  protected void history(Connection c, long aid, long oid, String old, String state, String reason)
      throws Exception {
    repositories.orderHistoryRepository.writeHistory(
        c, oid, aid, old, state, reason, Instant.now().toString());
  }

  protected String action(
      String user, String key, String binding, String expectedRole, Store.Work<String> work) {
    UUID.fromString(key);
    return db.write(
        c -> {
          var a = actor(c, user);
          role(a, expectedRole);
          String[] b = binding.split("\\|", -1);
          if (b[0].equals("ORDER")) own(a, repositories.orderRepository.findAction(c, b[1]));
          if (b[0].equals("JOB")) {
            var j = repositories.deliveryJobRepository.findAction(c, b[1]);
            require(n(j, "shipper_id") == n(a, "id"), "Job unavailable.");
          }
          var r = repositories.operationResultRepository.findAction(c, n(a, "id"), key);
          if (!r.isEmpty()) {
            require(
                binding.equals(s(r, "binding")), "Request ID already used for different input.");
            return s(r, "result");
          }
          String result = work.run(c);
          repositories.operationResultRepository.writeAction(c, n(a, "id"), key, binding, result);
          audit(c, n(a, "id"), b[0], binding);
          return result;
        });
  }
}
