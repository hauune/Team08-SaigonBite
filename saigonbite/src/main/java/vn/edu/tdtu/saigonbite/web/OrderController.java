package vn.edu.tdtu.saigonbite.web;

import static vn.edu.tdtu.saigonbite.application.ApplicationSupport.*;

import java.security.Principal;
import java.time.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.tdtu.saigonbite.application.*;
import vn.edu.tdtu.saigonbite.domain.*;

@Controller
public class OrderController {
  private final CheckoutService svc;

  public OrderController(CheckoutService svc) {
    this.svc = svc;
  }

  @PostMapping("/quote")
  String quote(Principal p, @RequestParam Map<String, String> f) {
    Map<Long, Integer> q = new TreeMap<>();
    for (var e : f.entrySet())
      if (e.getKey().startsWith("qty_"))
        q.put(Long.parseLong(e.getKey().substring(4)), Integer.parseInt(e.getValue()));
    Long oid = f.getOrDefault("orderId", "").isBlank() ? null : Long.valueOf(f.get("orderId"));
    var cart =
        new Cart(
            Long.parseLong(f.get("hubId")),
            q,
            f.get("recipient"),
            f.get("phone"),
            f.get("address"),
            Double.parseDouble(f.get("latitude")),
            Double.parseDouble(f.get("longitude")),
            f.get("voucher"),
            oid,
            Long.parseLong(f.getOrDefault("version", "0")));
    return "redirect:/quote/" + svc.quote(p.getName(), cart);
  }

  @GetMapping("/quote/{id}")
  String quoteView(Principal p, @PathVariable String id, Model m) {
    var a = svc.account(p.getName());
    m.addAttribute("account", a);
    m.addAttribute("q", svc.quotation(p.getName(), id));
    m.addAttribute("token", UUID.randomUUID().toString());
    m.addAttribute(
        "methods",
        s(a, "customer_type").equals("LOCAL")
            ? List.of("COD", "MOMO", "VIETQR")
            : List.of("COD", "VISA", "MASTERCARD"));
    return "quote";
  }

  @PostMapping("/simulate")
  String simulate(
      Principal p,
      @RequestParam String id,
      @RequestParam String method,
      @RequestParam String outcome) {
    svc.simulate(p.getName(), id, method, outcome);
    return "redirect:/quote/" + id;
  }

  @PostMapping("/accept")
  String accept(
      Principal p, @RequestParam String id, @RequestParam String token, RedirectAttributes r) {
    long oid = svc.accept(p.getName(), id, token);
    r.addFlashAttribute("success", "Order #" + oid + " saved. View your orders below.");
    return "redirect:/";
  }
}
