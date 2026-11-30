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
public class RefundController {
  private final RefundService svc;

  public RefundController(RefundService svc) {
    this.svc = svc;
  }

  @PostMapping("/refund")
  String refund(
      Principal p,
      @RequestParam long id,
      @RequestParam String outcome,
      @RequestParam String token) {
    svc.refund(p.getName(), id, outcome, token);
    return "redirect:/";
  }
}
