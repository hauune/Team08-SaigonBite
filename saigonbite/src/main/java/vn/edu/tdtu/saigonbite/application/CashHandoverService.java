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
public class CashHandoverService extends ApplicationSupport {
  public CashHandoverService(Store db, ObjectMapper json) {
    super(db, json);
  }

  public void handover(String user, String key) {
    action(
        user,
        key,
        "HANDOVER|all-held-at-own-hub",
        "KITCHEN",
        c -> {
          var a = actor(c, user);
          var held = repositories.cashCollectionRepository.listHandover(c, n(a, "hub_id"));
          require(!held.isEmpty(), "No held cash at this hub.");
          long amount = held.stream().mapToLong(r -> n(r, "amount")).sum();
          long id =
              repositories.cashHandoverRepository.createHandover(
                  c, n(a, "hub_id"), n(a, "id"), amount, Instant.now().toString());
          for (var r : held) repositories.cashCollectionRepository.writeHandover(c, id, n(r, "id"));
          return "saved";
        });
  }
}
