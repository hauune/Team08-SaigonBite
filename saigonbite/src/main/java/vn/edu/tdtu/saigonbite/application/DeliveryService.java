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
public class DeliveryService extends ApplicationSupport {
  public DeliveryService(Store db, ObjectMapper json) {
    super(db, json);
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
    var a = account(user);
    String bind =
        "JOB|" + jid + "|" + jv + "|" + ov + "|" + command + "|" + reason + "|" + notes + "|"
            + collected;
    action(
        user,
        key,
        bind,
        "SHIPPER",
        c -> {
          var j = repositories.deliveryJobRepository.findAction(c, jid);
          var o = repositories.orderRepository.findAction(c, n(j, "order_id"));
          require(
              n(j, "shipper_id") == n(a, "id") && n(j, "version") == jv && n(o, "version") == ov,
              "Job changed. Reload first.");
          String time = Instant.now().toString(), state;
          if (command.equals("PICKUP")) {
            require(
                s(j, "status").equals("ASSIGNED") && s(o, "status").equals("READY"),
                "Job is not ready for pickup.");
            repositories.deliveryJobRepository.writeDelivery(c, time, jid);
            state = "PICKED_UP";
          } else {
            require(
                s(j, "status").equals("IN_TRANSIT") && s(o, "status").equals("PICKED_UP"),
                "Job has no open delivery outcome.");
            if (command.equals("FAILED")) {
              require(
                  Set.of("CUSTOMER_UNREACHABLE", "OTHER").contains(reason)
                      && notes != null
                      && !notes.isBlank(),
                  "Failure reason and notes are required.");
              require(collected == null, "Failed delivery must not include cash collection.");
              if (reason.equals("CUSTOMER_UNREACHABLE")) {
                var contacts =
                    repositories.contactAttemptRepository.listDelivery(
                        c, jid, s(j, "picked_up_at"), time);
                require(
                    contacts.size() >= 3
                        && Duration.between(
                                    Instant.parse(s(contacts.get(0), "attempted_at")),
                                    Instant.parse(
                                        s(contacts.get(contacts.size() - 1), "attempted_at")))
                                .toMinutes()
                            >= 10,
                    "Record at least 3 unsuccessful contacts spanning 10 minutes after pickup.");
              }
              state = "DELIVERY_FAILED";
            } else {
              require(command.equals("DELIVERED"), "Invalid delivery outcome.");
              var p = repositories.paymentRepository.findQuote(c, n(o, "id"));
              if (s(p, "method").equals("COD")) {
                require(
                    collected != null
                        && collected == n(p, "amount")
                        && s(p, "status").equals("PENDING"),
                    "Collect exactly the full COD amount.");
                repositories.paymentRepository.writeDelivery(c, time, n(p, "id"));
                repositories.cashCollectionRepository.writeDelivery(
                    c, jid, n(p, "id"), collected, time);
              } else require(collected == null, "Online-paid orders require no cash.");
              state = "DELIVERED";
            }
            repositories.deliveryJobRepository.writeDelivery2(
                c, state.equals("DELIVERED") ? "DELIVERED" : "FAILED", time, reason, notes, jid);
          }
          repositories.orderRepository.writeDelivery(
              c, state, command.equals("PICKUP") ? null : time, n(o, "id"));
          history(c, n(a, "id"), n(o, "id"), s(o, "status"), state, notes);
          return state;
        });
  }

  public void contact(String user, long jid) {
    db.write(
        c -> {
          var a = actor(c, user);
          role(a, "SHIPPER");
          var j = repositories.deliveryJobRepository.findAction(c, jid);
          require(
              n(j, "shipper_id") == n(a, "id") && s(j, "status").equals("IN_TRANSIT"),
              "Contacts require your in-transit job.");
          repositories.contactAttemptRepository.writeContact(
              c, jid, n(a, "id"), Instant.now().toString());
          return null;
        });
  }
}
