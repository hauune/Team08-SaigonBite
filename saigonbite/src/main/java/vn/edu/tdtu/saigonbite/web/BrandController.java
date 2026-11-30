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
public class BrandController {
  private final BrandManagementService svc;

  public BrandController(BrandManagementService svc) {
    this.svc = svc;
  }

  @PostMapping("/brand")
  String brand(
      Principal p,
      @RequestParam(defaultValue = "0") long id,
      @RequestParam(defaultValue = "0") long version,
      @RequestParam(defaultValue = "") String name,
      @RequestParam(defaultValue = "") String description,
      @RequestParam String command,
      @RequestParam String token) {
    svc.brand(p.getName(), id, version, name, description, command, token);
    return "redirect:/";
  }
}
