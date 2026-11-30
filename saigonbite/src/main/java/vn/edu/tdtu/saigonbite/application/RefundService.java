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
public class RefundService extends ApplicationSupport {
  public RefundService(Store db, ObjectMapper json) {
    super(db, json);
  }

  public void refund(String user, long id, String outcome, String key) {
    action(
        user,
        key,
        "REFUND|" + id + "|" + outcome,
        "OFFICE",
        c -> {
          var r = repositories.refundRequestRepository.findRefund(c, id);
          require(
              !r.isEmpty() && !s(r, "status").equals("COMPLETED"),
              "Refund already completed or unavailable.");
          if (outcome.equals("APPROVE")) {
            require(s(r, "status").equals("PENDING"), "Refund is not pending.");
            repositories.refundRequestRepository.writeRefund(c, id);
          } else {
            require(
                Set.of("SUCCESS", "FAILED").contains(outcome)
                    && Set.of("APPROVED", "FAILED").contains(s(r, "status")),
                "Approve the refund before simulation.");
            repositories.refundAttemptRepository.writeRefund(
                c, id, outcome, Instant.now().toString());
            if (outcome.equals("SUCCESS")) {
              var p = repositories.paymentRepository.findRefund(c, n(r, "payment_id"));
              require(
                  n(p, "refunded") + n(r, "amount") <= n(p, "amount"),
                  "Refund exceeds original payment.");
              repositories.paymentRepository.writeRefund(c, n(r, "amount"), n(r, "payment_id"));
            }
            repositories.refundRequestRepository.writeRefund2(
                c,
                outcome.equals("SUCCESS") ? "COMPLETED" : "FAILED",
                outcome.equals("SUCCESS") ? Instant.now().toString() : null,
                id);
          }
          return "saved";
        });
  }
}
