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
public class CheckoutService extends ApplicationSupport {
  private final PricingService pricing;

  public CheckoutService(Store db, ObjectMapper json, PricingService pricing) {
    super(db, json);
    this.pricing = pricing;
  }

  public String quote(String user, Cart cart) {
    return db.write(
        c -> {
          var a = actor(c, user);
          role(a, "CUSTOMER");
          if (cart.orderId() != null) {
            var o = repositories.orderRepository.findAction(c, cart.orderId());
            own(a, o);
            require(
                s(o, "status").equals("PLACED")
                    && n(o, "version") == cart.version()
                    && n(o, "hub_id") == cart.hubId(),
                "Order changed. Reload before editing.");
          }
          Quote q = pricing.calculate(c, cart);
          String method = null;
          if (cart.orderId() != null) {
            var p = repositories.paymentRepository.findQuote(c, cart.orderId());
            method = s(p, "method");
            require(
                method.equals("COD") || n(p, "amount") == q.total(),
                "Prepaid edits must keep the same total. Cancel and reorder to change the total.");
          }
          String id = UUID.randomUUID().toString();
          repositories.checkoutQuotationRepository.writeQuote(
              c,
              id,
              n(a, "id"),
              cart.orderId(),
              cart.version(),
              encode(q),
              method,
              Instant.now().toString());
          return id;
        });
  }

  public Map<String, Object> quotation(String user, String id) {
    return db.read(
        c -> {
          var a = actor(c, user);
          role(a, "CUSTOMER");
          var q = repositories.checkoutQuotationRepository.findQuotation(c, id, n(a, "id"));
          require(!q.isEmpty(), "Quotation unavailable.");
          q.put("value", json.readValue(s(q, "payload"), Quote.class));
          return q;
        });
  }

  public void simulate(String user, String id, String method, String outcome) {
    db.write(
        c -> {
          var a = actor(c, user);
          role(a, "CUSTOMER");
          var q = repositories.checkoutQuotationRepository.findSimulate(c, id, n(a, "id"));
          require(!q.isEmpty(), "Quotation is no longer open.");
          Set<String> allowed =
              s(a, "customer_type").equals("LOCAL")
                  ? Set.of("COD", "MOMO", "VIETQR")
                  : Set.of("COD", "VISA", "MASTERCARD");
          require(allowed.contains(method), "Payment method not permitted.");
          require(
              Set.of("SUCCESS", "FAILED", "CANCELLED").contains(outcome),
              "Invalid simulation outcome.");
          repositories.checkoutQuotationRepository.writeSimulate(
              c, method, method.equals("COD") ? null : outcome, id);
          return null;
        });
  }

  public long accept(String user, String id, String key) {
    var a = account(user);
    var qm = quotation(user, id);
    Quote pre = (Quote) qm.get("value");
    String binding =
        pre.cart().orderId() == null
            ? "CHECKOUT|" + id
            : "ORDER|" + pre.cart().orderId() + "|EDIT|" + id;
    return Long.parseLong(
        action(
            user,
            key,
            binding,
            "CUSTOMER",
            c -> {
              var q = repositories.checkoutQuotationRepository.findQuotation(c, id, n(a, "id"));
              require(s(q, "status").equals("OPEN"), "Quotation has already been used.");
              Quote quoted = json.readValue(s(q, "payload"), Quote.class),
                  fresh = pricing.calculate(c, quoted.cart());
              require(
                  encode(fresh).equals(encode(quoted)),
                  "Prices or availability changed. Request a fresh quotation.");
              String method = s(q, "method");
              require(!method.isEmpty(), "Choose a payment method first.");
              Long oid = quoted.cart().orderId();
              Cart cart = quoted.cart();
              if (oid == null) {
                require(
                    method.equals("COD") || s(q, "outcome").equals("SUCCESS"),
                    "A successful online simulation is required.");
                oid =
                    repositories.orderRepository.createAccept(
                        c,
                        n(a, "id"),
                        cart.hubId(),
                        cart.recipient(),
                        cart.phone(),
                        cart.address(),
                        cart.latitude(),
                        cart.longitude(),
                        fresh.subtotal(),
                        fresh.quiet(),
                        fresh.discount(),
                        fresh.fee(),
                        fresh.total(),
                        Instant.now().toString());
                repositories.paymentRepository.writeAccept(
                    c,
                    oid,
                    method,
                    method.equals("COD") ? "PENDING" : "PAID",
                    fresh.total(),
                    method.equals("COD") ? null : Instant.now().toString());
                history(c, n(a, "id"), oid, null, "PLACED", null);
              } else {
                var o = repositories.orderRepository.findAction(c, oid);
                own(a, o);
                require(
                    s(o, "status").equals("PLACED") && n(o, "version") == cart.version(),
                    "Order changed. Reload before editing.");
                var p = repositories.paymentRepository.findQuote(c, oid);
                require(
                    method.equals(s(p, "method"))
                        && (method.equals("COD")
                            ? s(p, "status").equals("PENDING")
                            : s(p, "status").equals("PAID") && n(p, "amount") == fresh.total()),
                    "Payment rules do not permit this edit.");
                repositories.orderRepository.writeAccept(
                    c,
                    cart.recipient(),
                    cart.phone(),
                    cart.address(),
                    cart.latitude(),
                    cart.longitude(),
                    fresh.subtotal(),
                    fresh.quiet(),
                    fresh.discount(),
                    fresh.fee(),
                    fresh.total(),
                    oid);
                repositories.orderLineRepository.writeAccept(c, oid);
                if (method.equals("COD"))
                  repositories.paymentRepository.writeAccept2(c, fresh.total(), oid);
                repositories.voucherUsageRepository.writeAccept(c, oid);
              }
              for (Line l : fresh.lines())
                repositories.orderLineRepository.writeAccept2(
                    c, oid, l.offeringId(), l.name(), l.price(), l.quantity());
              if (fresh.voucherId() != null)
                repositories.voucherUsageRepository.writeAccept2(
                    c, oid, fresh.voucherId(), fresh.discount());
              repositories.checkoutQuotationRepository.writeAccept(c, oid, id);
              return oid.toString();
            }));
  }
}
