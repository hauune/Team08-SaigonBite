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
public class DeliveryController {
  private final DeliveryService svc;

  public DeliveryController(DeliveryService svc) {
    this.svc = svc;
  }

  @PostMapping("/delivery")
  String delivery(
      Principal p,
      @RequestParam long id,
      @RequestParam long jobVersion,
      @RequestParam long orderVersion,
      @RequestParam String command,
      @RequestParam(defaultValue = "") String reason,
      @RequestParam(defaultValue = "") String notes,
      @RequestParam(required = false) Long collected,
      @RequestParam String token,
      RedirectAttributes r) {
    svc.delivery(
        p.getName(), id, jobVersion, orderVersion, command, reason, notes, collected, token);
    r.addFlashAttribute("success", "Delivery action saved.");
    return "redirect:/";
  }

  @PostMapping("/contact")
  String contact(Principal p, @RequestParam long id, RedirectAttributes r) {
    svc.contact(p.getName(), id);
    r.addFlashAttribute("success", "Unsuccessful contact recorded at the current time.");
    return "redirect:/";
  }
}
