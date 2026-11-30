package vn.edu.tdtu.saigonbite.application;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import vn.edu.tdtu.saigonbite.domain.*;
import vn.edu.tdtu.saigonbite.persistence.Store;

@Service
public class OrderModificationService extends ApplicationSupport {
  public OrderModificationService(Store db, ObjectMapper json) {
    super(db, json);
  }

  public void cancelOrder(
      String user, long oid, long version, String command, String reason, String key) {
    var a = account(user);
    require(command.equals("CANCEL"), "Customer action must be CANCEL.");
    String expected = "CUSTOMER";
    action(
        user,
        key,
        "ORDER|" + oid + "|" + command + "|" + version + "|" + reason,
        expected,
        c -> {
          var o = repositories.orderRepository.findAction(c, oid);
          own(a, o);
          require(n(o, "version") == version, "Order changed. Reload first.");
          String old = s(o, "status"), next;
          switch (command) {
            case "CANCEL":
              require(old.equals("PLACED"), "Only Placed orders may be cancelled or rejected.");
              require(reason != null && !reason.isBlank(), "A reason is required.");
              next = command.equals("CANCEL") ? "CANCELLED" : "REJECTED";
              var p = repositories.paymentRepository.findQuote(c, oid);
              if (!s(p, "method").equals("COD")) {
                require(
                    n(p, "refunded") == 0
                        && repositories
                            .refundRequestRepository
                            .findOrderAction(c, n(p, "id"))
                            .isEmpty(),
                    "Refund conflict.");
                repositories.refundRequestRepository.writeOrderAction(
                    c, n(p, "id"), command + ": " + reason, n(p, "amount"));
              }
              break;
            default:
              throw new IllegalArgumentException("Unknown action.");
          }
          repositories.orderRepository.writeOrderAction(c, next, oid);
          history(c, n(a, "id"), oid, old, next, reason);
          return next;
        });
  }
}
