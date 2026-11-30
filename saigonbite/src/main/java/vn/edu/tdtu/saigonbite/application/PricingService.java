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

@Service
public class PricingService extends ApplicationSupport {
  public PricingService(Store db, ObjectMapper json) {
    super(db, json);
  }

  public Quote calculate(Connection c, Cart cart) throws Exception {
    require(
        cart.recipient() != null
            && !cart.recipient().isBlank()
            && cart.phone() != null
            && !cart.phone().isBlank()
            && cart.address() != null
            && !cart.address().isBlank(),
        "Recipient, contact and address are required.");
    require(
        Double.isFinite(cart.latitude())
            && Double.isFinite(cart.longitude())
            && Math.abs(cart.latitude()) <= 90
            && Math.abs(cart.longitude()) <= 180,
        "Invalid coordinates.");
    var hub = repositories.hubRepository.findCalculate(c, cart.hubId());
    require(!hub.isEmpty(), "Hub unavailable.");
    long active =
        n(
            repositories.orderRepository.findCalculate(
                c, cart.hubId(), cart.orderId() == null ? -1 : cart.orderId()),
            "n");
    require(active < n(hub, "capacity"), "This hub is full. Choose another hub.");
    double distance =
        distance(
            ((Number) hub.get("latitude")).doubleValue(),
            ((Number) hub.get("longitude")).doubleValue(),
            cart.latitude(),
            cart.longitude());
    require(distance <= 7, "Delivery is limited to 7 km from the hub.");
    List<Line> lines = new ArrayList<>();
    long subtotal = 0;
    for (var e : cart.quantities().entrySet()) {
      require(e.getValue() >= 0 && e.getValue() <= 100, "Quantity must be between 0 and 100.");
      if (e.getValue() == 0) continue;
      var i = repositories.hubOfferingRepository.findCalculate(c, e.getKey(), cart.hubId());
      require(!i.isEmpty(), "An item is unavailable. Review your selection.");
      lines.add(new Line(e.getKey(), s(i, "name"), n(i, "price"), e.getValue()));
      subtotal = Math.addExact(subtotal, Math.multiplyExact(n(i, "price"), e.getValue()));
    }
    require(!lines.isEmpty(), "Choose at least one item.");
    long quiet = active * 100 < n(hub, "capacity") * 40 ? percent(subtotal, 10) : 0;
    long discount = 0;
    Long voucherId = null;
    if (cart.voucher() != null && !cart.voucher().isBlank()) {
      var v = repositories.voucherRepository.findCalculate(c, cart.voucher().trim());
      require(
          !v.isEmpty() && Instant.parse(s(v, "valid_until")).isAfter(Instant.now()),
          "Voucher is unavailable or expired.");
      require(subtotal >= n(v, "minimum"), "Voucher minimum food subtotal has not been met.");
      long used = n(repositories.voucherUsageRepository.findCalculate(c, n(v, "id")), "n");
      boolean existing =
          !repositories
              .voucherUsageRepository
              .findCalculate2(c, n(v, "id"), cart.orderId() == null ? -1 : cart.orderId())
              .isEmpty();
      require(existing || used < n(v, "usage_limit"), "Voucher usage limit reached.");
      voucherId = n(v, "id");
      long remaining = subtotal - quiet;
      discount =
          Math.min(
              remaining,
              s(v, "kind").equals("PERCENTAGE")
                  ? percent(remaining, n(v, "value"))
                  : n(v, "value"));
    }
    long fee = 15000 + (distance > 2 ? (long) Math.ceil(distance - 2) * 5000 : 0);
    return new Quote(
        cart,
        lines,
        subtotal,
        quiet,
        discount,
        fee,
        subtotal - quiet - discount + fee,
        distance,
        voucherId);
  }

  public static long percent(long amount, long percent) {
    return BigDecimal.valueOf(amount)
        .multiply(BigDecimal.valueOf(percent))
        .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP)
        .longValueExact();
  }

  public static double distance(double lat1, double lon1, double lat2, double lon2) {
    double dlat = Math.toRadians(lat2 - lat1), dlon = Math.toRadians(lon2 - lon1);
    double a =
        Math.pow(Math.sin(dlat / 2), 2)
            + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.pow(Math.sin(dlon / 2), 2);
    return 6371 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(Math.max(0, 1 - a)));
  }
}
