package vn.edu.tdtu.saigonbite.web;

import static vn.edu.tdtu.saigonbite.application.ApplicationSupport.*;

import java.nio.charset.StandardCharsets;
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
public class ReportController {
  private final ReportingService svc;

  public ReportController(ReportingService svc) {
    this.svc = svc;
  }

  @PostMapping("/report")
  String report(
      Principal p,
      @RequestParam String type,
      @RequestParam(required = false) Long hub,
      @RequestParam(required = false) LocalDate start,
      @RequestParam(required = false) LocalDate end) {
    return "redirect:/report/" + svc.report(p.getName(), type, hub, start, end);
  }

  @GetMapping("/report/{id}")
  String reportView(Principal p, @PathVariable String id, Model m) {
    m.addAttribute("account", svc.account(p.getName()));
    m.addAttribute("report", svc.snapshot(p.getName(), id));
    return "report";
  }

  @GetMapping("/report/{id}/csv")
  ResponseEntity<byte[]> csv(Principal p, @PathVariable String id) {
    return ResponseEntity.ok()
        .header(
            HttpHeaders.CONTENT_DISPOSITION,
            "attachment; filename=saigonbite-" + UUID.fromString(id) + ".csv")
        .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
        .body(svc.csv(p.getName(), id).getBytes(StandardCharsets.UTF_8));
  }
}
