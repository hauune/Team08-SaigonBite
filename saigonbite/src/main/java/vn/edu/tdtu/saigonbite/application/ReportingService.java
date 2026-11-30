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
public class ReportingService extends ApplicationSupport {
  public ReportingService(Store db, ObjectMapper json) {
    super(db, json);
  }

  public String report(String user, String type, Long hub, LocalDate start, LocalDate end) {
    var a = account(user);
    role(a, "MANAGER");
    return db.write(
        c -> {
          require(Set.of("SALES", "WORKLOAD", "DELIVERY").contains(type), "Invalid report type.");
          if (hub != null)
            require(
                !repositories.reportQueryRepository.findReport(c, hub).isEmpty(), "Invalid hub.");
          String from = "", until = "";
          if (!type.equals("WORKLOAD")) {
            require(
                start != null && end != null && !start.isAfter(end),
                "Enter valid start/end dates.");
            from = start.atStartOfDay(ZoneId.of("Asia/Ho_Chi_Minh")).toInstant().toString();
            until =
                end.plusDays(1).atStartOfDay(ZoneId.of("Asia/Ho_Chi_Minh")).toInstant().toString();
          }
          String filter =
              hub == null
                  ? "All hubs"
                  : s(repositories.reportQueryRepository.findReport2(c, hub), "name");
          String filters =
              filter
                  + " · "
                  + (type.equals("WORKLOAD")
                      ? "Current workload; no date range"
                      : start + " to " + end)
                  + " · Asia/Ho_Chi_Minh";
          Report report;
          if (type.equals("WORKLOAD")) {
            List<List<String>> rr = new ArrayList<>();
            for (var h : repositories.reportQueryRepository.listReport(c, hub, hub)) {
              long active = n(h, "active"), cap = n(h, "capacity");
              rr.add(
                  List.of(
                      s(h, "name"),
                      "" + active,
                      "" + cap,
                      String.format(Locale.ROOT, "%.1f%%", active * 100.0 / cap),
                      active >= cap ? "Full" : active * 100 < cap * 40 ? "Quiet" : "Normal"));
            }
            report =
                new Report(
                    List.of("Hub", "Active orders", "Capacity", "Utilisation", "Workload"),
                    rr,
                    List.of("Current workload snapshot. Classification uses unrounded values."));
          } else if (type.equals("SALES")) {
            var os = repositories.reportQueryRepository.listReport2(c, from, until, hub, hub);
            long food =
                os.stream()
                    .mapToLong(
                        o -> n(o, "subtotal") - n(o, "quiet_discount") - n(o, "voucher_discount"))
                    .sum();
            var rs = repositories.reportQueryRepository.listReport3(c, from, until, hub, hub);
            report =
                new Report(
                    List.of("Measure", "Value"),
                    List.of(
                        List.of("Delivered orders", "" + os.size()),
                        List.of("Food sales after discounts (VND)", "" + food),
                        List.of("Completed refunds", "" + rs.size()),
                        List.of(
                            "Refund amount (VND)",
                            "" + rs.stream().mapToLong(r -> n(r, "amount")).sum())),
                    List.of(
                        "Sales use delivery completion dates and exclude delivery fees.",
                        "Refunds shown separately by refund completion date.",
                        os.isEmpty() && rs.isEmpty() ? "No matching records." : ""));
          } else {
            var js = repositories.reportQueryRepository.listReport4(c, from, until, hub, hub);
            long delivered = 0, samples = 0, seconds = 0, excluded = 0;
            for (var j : js)
              if (s(j, "status").equals("DELIVERED")) {
                delivered++;
                try {
                  long sec =
                      Duration.between(
                              Instant.parse(s(j, "picked_up_at")),
                              Instant.parse(s(j, "outcome_at")))
                          .getSeconds();
                  if (sec < 0) throw new IllegalArgumentException();
                  seconds += sec;
                  samples++;
                } catch (Exception e) {
                  excluded++;
                }
              }
            report =
                new Report(
                    List.of("Measure", "Value"),
                    List.of(
                        List.of("Delivered", "" + delivered),
                        List.of("Failed", "" + (js.size() - delivered)),
                        List.of(
                            "Success rate",
                            js.isEmpty()
                                ? "N/A"
                                : String.format(
                                    Locale.ROOT, "%.1f%%", 100.0 * delivered / js.size())),
                        List.of(
                            "Average successful delivery (minutes)",
                            samples == 0
                                ? "N/A"
                                : String.format(Locale.ROOT, "%.1f", seconds / 60.0 / samples)),
                        List.of("Excluded duration records", "" + excluded)),
                    List.of(
                        "Final outcomes within the selected period.",
                        "Average duration includes valid successful deliveries only.",
                        js.isEmpty() ? "No matching records." : ""));
          }
          String id = UUID.randomUUID().toString();
          repositories.reportQueryRepository.writeReport(
              c, id, n(a, "id"), type, filters, Instant.now().toString(), encode(report));
          return id;
        });
  }

  public Map<String, Object> snapshot(String user, String id) {
    return db.read(
        c -> {
          var a = actor(c, user);
          role(a, "MANAGER");
          var r = repositories.reportSnapshotRepository.findSnapshot(c, id, n(a, "id"));
          require(!r.isEmpty(), "Snapshot unavailable. Generate the report again.");
          r.put("value", json.readValue(s(r, "report_json"), Report.class));
          return r;
        });
  }

  public String csv(String user, String id) {
    var r = snapshot(user, id);
    Report v = (Report) r.get("value");
    StringBuilder b = new StringBuilder("\ufeff");
    for (var row :
        List.of(
            List.of("SaigonBite", s(r, "type")),
            List.of("Filters", s(r, "filters")),
            List.of("Generated", s(r, "generated_at")),
            v.headings())) csvRow(b, row);
    for (var row : v.rows()) csvRow(b, row);
    for (String note : v.notes()) if (!note.isBlank()) csvRow(b, List.of("Note", note));
    return b.toString();
  }

  private void csvRow(StringBuilder b, List<String> row) {
    b.append(
            row.stream()
                .map(
                    v -> {
                      String safe = v.matches("^[=+@\\-].*") ? "'" + v : v;
                      return "\"" + safe.replace("\"", "\"\"") + "\"";
                    })
                .reduce((x, y) -> x + "," + y)
                .orElse(""))
        .append("\r\n");
  }
}
