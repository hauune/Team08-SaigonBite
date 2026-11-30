package vn.edu.tdtu.saigonbite.web;

import static vn.edu.tdtu.saigonbite.application.ApplicationSupport.*;

import java.security.Principal;
import java.time.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import vn.edu.tdtu.saigonbite.application.*;
import vn.edu.tdtu.saigonbite.domain.*;

@Controller
public class HomeController {
  private final DashboardService svc;

  public HomeController(DashboardService svc) {
    this.svc = svc;
  }

  @GetMapping("/login")
  String login() {
    return "login";
  }

  @GetMapping("/")
  String home(
      Principal p,
      Model m,
      @RequestParam(defaultValue = "1") long hub,
      @RequestParam(required = false) Long edit) {

    m.addAttribute("token", UUID.randomUUID().toString());
    m.addAttribute("hub", hub);
    m.addAttribute("today", LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh")));
    m.addAllAttributes(svc.workspace(p.getName(), hub, edit));
    return "home";
  }
}
