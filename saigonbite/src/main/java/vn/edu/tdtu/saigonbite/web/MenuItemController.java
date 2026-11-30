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
public class MenuItemController {
  private final MenuItemManagementService svc;

  public MenuItemController(MenuItemManagementService svc) {
    this.svc = svc;
  }

  @PostMapping("/item")
  String item(
      Principal p,
      @RequestParam(defaultValue = "0") long id,
      @RequestParam(defaultValue = "0") long version,
      @RequestParam long brand,
      @RequestParam(defaultValue = "") String name,
      @RequestParam(defaultValue = "") String description,
      @RequestParam(defaultValue = "0") long price,
      @RequestParam(required = false) List<Long> hubs,
      @RequestParam String command,
      @RequestParam String token) {
    svc.item(
        p.getName(),
        id,
        version,
        brand,
        name,
        description,
        price,
        hubs == null ? List.of() : hubs,
        command,
        token);
    return "redirect:/";
  }
}
