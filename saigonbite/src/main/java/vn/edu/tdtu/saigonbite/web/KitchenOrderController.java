package vn.edu.tdtu.saigonbite.web;

import static vn.edu.tdtu.saigonbite.application.ApplicationSupport.*;

import java.security.Principal;
import java.time.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.tdtu.saigonbite.application.*;
import vn.edu.tdtu.saigonbite.domain.*;

@Controller
public class KitchenOrderController {
  private final KitchenOrderService svc;

  public KitchenOrderController(KitchenOrderService svc) {
    this.svc = svc;
  }

  @PostMapping("/kitchen/order")
  String order(
      Principal p,
      @RequestParam long id,
      @RequestParam long version,
      @RequestParam String command,
      @RequestParam(defaultValue = "") String reason,
      @RequestParam String token,
      RedirectAttributes r) {
    svc.decideOrder(p.getName(), id, version, command, reason, token);
    r.addFlashAttribute("success", "Order action saved: " + command);
    return "redirect:/";
  }
}
