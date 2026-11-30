package vn.edu.tdtu.saigonbite.web;

import static vn.edu.tdtu.saigonbite.application.ApplicationSupport.*;

import java.security.Principal;
import java.time.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import vn.edu.tdtu.saigonbite.application.*;
import vn.edu.tdtu.saigonbite.domain.*;

@Controller
public class CashHandoverController {
  private final CashHandoverService svc;

  public CashHandoverController(CashHandoverService svc) {
    this.svc = svc;
  }

  @PostMapping("/handover")
  String handover(Principal p, @RequestParam String token) {
    svc.handover(p.getName(), token);
    return "redirect:/";
  }
}
