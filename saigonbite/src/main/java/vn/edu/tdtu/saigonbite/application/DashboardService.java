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
public class DashboardService extends ApplicationSupport {
  public DashboardService(Store db, ObjectMapper json) {
    super(db, json);
  }

  public Map<String, Object> workspace(String user, long hub, Long edit) {
    var a = account(user);
    var model = new HashMap<String, Object>();
    model.put("account", a);
    db.read(
        c -> {
          model.put("hubs", repositories.hubRepository.listDashboard(c));
          model.put("assignedHub", repositories.hubRepository.findDashboard(c, a.get("hub_id")));
          model.put("brands", repositories.brandRepository.listDashboard(c));
          model.put("items", repositories.menuItemRepository.listDashboard(c));
          model.put("menu", repositories.hubOfferingRepository.listDashboard(c, hub));
          String role = s(a, "role");
          var visibleOrders =
              repositories.orderRepository.listDashboard(c, role, n(a, "id"), role, n(a, "hub_id"));
          model.put("orders", visibleOrders);
          Map<Long, List<Map<String, Object>>> lineMap = new HashMap<>();
          for (var o : visibleOrders)
            lineMap.put(n(o, "id"), repositories.orderLineRepository.listDashboard(c, n(o, "id")));
          model.put("lines", lineMap);
          Map<Long, List<Long>> enabled = new HashMap<>();
          for (var f : repositories.hubOfferingRepository.listDashboard2(c))
            enabled.computeIfAbsent(n(f, "item_id"), k -> new ArrayList<>()).add(n(f, "hub_id"));
          model.put("enabled", enabled);
          model.put("jobs", repositories.deliveryJobRepository.listDashboard(c, n(a, "id")));
          model.put(
              "refunds",
              role.equals("OFFICE")
                  ? repositories.refundRequestRepository.listDashboard(c)
                  : List.of());
          model.put(
              "snapshots", repositories.reportSnapshotRepository.listDashboard(c, n(a, "id")));
          model.put(
              "audit",
              role.equals("ADMIN") ? repositories.auditRepository.listDashboard(c) : List.of());
          if (edit != null) {
            var o = repositories.orderRepository.findDashboard(c, edit, n(a, "id"));
            require(!o.isEmpty() && n(o, "hub_id") == hub, "Order cannot be edited here.");
            model.put("edit", o);
          }
          return null;
        });
    return model;
  }
}
