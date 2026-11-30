package vn.edu.tdtu.saigonbite;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import java.nio.file.Files;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import vn.edu.tdtu.saigonbite.persistence.Store;

/** HTTP-to-SQL post-condition checks through the actual use-case controllers and services. */
@SpringBootTest
@AutoConfigureMockMvc
class AcceptanceFlowTest {
  @DynamicPropertySource
  static void database(DynamicPropertyRegistry r) {
    r.add(
        "saigonbite.database",
        () -> {
          try {
            return Files.createTempDirectory("saigonbite-acceptance-")
                .resolve("test.db")
                .toString();
          } catch (Exception e) {
            throw new IllegalStateException(e);
          }
        });
  }

  @Autowired MockMvc mvc;
  @Autowired Store db;

  String key() {
    return UUID.randomUUID().toString();
  }

  @Test
  void sixUseCasesReachTheirPostConditionsThroughMvc() throws Exception {
    // UC14: create and read a brand/item, then update and archive after the order journey.
    mvc.perform(
            post("/brand")
                .with(user("admin"))
                .with(csrf())
                .param("name", "Acceptance Brand")
                .param("description", "Test brand")
                .param("command", "SAVE")
                .param("token", key()))
        .andExpect(status().is3xxRedirection());
    long brand =
        db.read(
            c ->
                ((Number)
                        one(c, "select id from brands where name=?", "Acceptance Brand").get("id"))
                    .longValue());
    mvc.perform(
            post("/item")
                .with(user("admin"))
                .with(csrf())
                .param("brand", "" + brand)
                .param("name", "Acceptance Meal")
                .param("description", "Test meal")
                .param("price", "50000")
                .param("hubs", "1")
                .param("command", "SAVE")
                .param("token", key()))
        .andExpect(status().is3xxRedirection());
    long offering =
        db.read(
            c ->
                ((Number)
                        one(
                                c,
                                "select f.id from offerings f join items i on i.id=f.item_id where"
                                    + " i.name=?",
                                "Acceptance Meal")
                            .get("id"))
                    .longValue());
    long item =
        db.read(
            c ->
                ((Number) one(c, "select id from items where name=?", "Acceptance Meal").get("id"))
                    .longValue());

    // UC3: accept one COD order. One payment and one initial history entry must exist.
    String quoteLocation =
        mvc.perform(
                post("/quote")
                    .with(user("local"))
                    .with(csrf())
                    .param("hubId", "1")
                    .param("qty_" + offering, "1")
                    .param("recipient", "Acceptance Customer")
                    .param("phone", "0901234567")
                    .param("address", "Synthetic test address")
                    .param("latitude", "10.7800")
                    .param("longitude", "106.7050"))
            .andExpect(status().is3xxRedirection())
            .andReturn()
            .getResponse()
            .getRedirectedUrl();
    String quote = quoteLocation.substring(quoteLocation.lastIndexOf('/') + 1);
    mvc.perform(
            post("/simulate")
                .with(user("local"))
                .with(csrf())
                .param("id", quote)
                .param("method", "COD")
                .param("outcome", "SUCCESS"))
        .andExpect(status().is3xxRedirection());
    String acceptanceKey = key();
    for (int i = 0; i < 2; i++)
      mvc.perform(
              post("/accept")
                  .with(user("local"))
                  .with(csrf())
                  .param("id", quote)
                  .param("token", acceptanceKey))
          .andExpect(status().is3xxRedirection());
    long order =
        db.read(
            c ->
                ((Number)
                        one(c, "select accepted_order_id id from quotations where id=?", quote)
                            .get("id"))
                    .longValue());
    assertEquals(
        1,
        db.read(c -> rows(c, "select * from payments where order_id=?", order).size()).intValue());
    assertEquals(
        1,
        db.read(c -> rows(c, "select * from history where order_id=?", order).size()).intValue());

    // UC5: an accepted COD edit retains order identity and increments its version once.
    String editLocation =
        mvc.perform(
                post("/quote")
                    .with(user("local"))
                    .with(csrf())
                    .param("hubId", "1")
                    .param("orderId", "" + order)
                    .param("version", "0")
                    .param("qty_" + offering, "2")
                    .param("recipient", "Acceptance Customer")
                    .param("phone", "0901234567")
                    .param("address", "Updated synthetic address")
                    .param("latitude", "10.7800")
                    .param("longitude", "106.7050"))
            .andExpect(status().is3xxRedirection())
            .andReturn()
            .getResponse()
            .getRedirectedUrl();
    String edit = editLocation.substring(editLocation.lastIndexOf('/') + 1);
    mvc.perform(
            post("/accept")
                .with(user("local"))
                .with(csrf())
                .param("id", edit)
                .param("token", key()))
        .andExpect(status().is3xxRedirection());
    assertEquals(
        1,
        db.read(
                c ->
                    ((Number) one(c, "select version from orders where id=?", order).get("version"))
                        .intValue())
            .intValue());
    assertEquals(
        2,
        db.read(
                c ->
                    ((Number)
                            one(c, "select quantity from order_lines where order_id=?", order)
                                .get("quantity"))
                        .intValue())
            .intValue());

    // Separate controllers refuse a customer kitchen decision and a cross-hub staff decision.
    for (String wrong : new String[] {"local", "kitchen7"}) {
      mvc.perform(
              post("/kitchen/order")
                  .with(user(wrong))
                  .with(csrf())
                  .param("id", "" + order)
                  .param("version", "1")
                  .param("command", "CONFIRM")
                  .param("token", key()))
          .andExpect(view().name("problem"));
    }
    assertEquals(
        "PLACED",
        db.read(c -> one(c, "select status from orders where id=?", order).get("status")));

    // UC7 and supporting preparation: the owning hub confirms, prepares, marks Ready and assigns.
    int version = 1;
    for (String command : new String[] {"CONFIRM", "PREPARE", "READY", "ASSIGN"}) {
      mvc.perform(
              post("/kitchen/order")
                  .with(user("kitchen"))
                  .with(csrf())
                  .param("id", "" + order)
                  .param("version", "" + version)
                  .param("command", command)
                  .param("token", key()))
          .andExpect(status().is3xxRedirection());
      if (!command.equals("ASSIGN")) version++;
    }
    long job =
        db.read(
            c ->
                ((Number) one(c, "select id from jobs where order_id=?", order).get("id"))
                    .longValue());

    // UC10: pickup and successful full COD collection save order, job and payment together.
    mvc.perform(
            post("/delivery")
                .with(user("shipper"))
                .with(csrf())
                .param("id", "" + job)
                .param("jobVersion", "0")
                .param("orderVersion", "4")
                .param("command", "PICKUP")
                .param("token", key()))
        .andExpect(status().is3xxRedirection());
    long total =
        db.read(
            c ->
                ((Number) one(c, "select total from orders where id=?", order).get("total"))
                    .longValue());
    mvc.perform(
            post("/delivery")
                .with(user("shipper"))
                .with(csrf())
                .param("id", "" + job)
                .param("jobVersion", "1")
                .param("orderVersion", "5")
                .param("command", "DELIVERED")
                .param("collected", "" + total)
                .param("token", key()))
        .andExpect(status().is3xxRedirection());
    assertEquals(
        "DELIVERED",
        db.read(c -> one(c, "select status from orders where id=?", order).get("status")));
    assertEquals(
        "PAID",
        db.read(c -> one(c, "select status from payments where order_id=?", order).get("status")));
    assertEquals(
        total,
        db.read(
                c ->
                    ((Number)
                            one(c, "select amount from cash_collections where job_id=?", job)
                                .get("amount"))
                        .longValue())
            .longValue());

    // UC16: generation stores a snapshot and export uses the stored result.
    String date = LocalDate.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh")).toString();
    String report =
        mvc.perform(
                post("/report")
                    .with(user("manager"))
                    .with(csrf())
                    .param("type", "SALES")
                    .param("start", date)
                    .param("end", date))
            .andExpect(status().is3xxRedirection())
            .andReturn()
            .getResponse()
            .getRedirectedUrl();
    String csv =
        mvc.perform(get(report + "/csv").with(user("manager")))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
    assertTrue(csv.contains("Delivered orders"));
    assertTrue(csv.contains("Food sales after discounts"));
    mvc.perform(get(report).with(user("local"))).andExpect(view().name("problem"));

    // UC14: editing a catalogue price and archiving preserve accepted line snapshots.
    mvc.perform(
            post("/item")
                .with(user("admin"))
                .with(csrf())
                .param("id", "" + item)
                .param("version", "0")
                .param("brand", "" + brand)
                .param("name", "Acceptance Meal")
                .param("description", "Updated meal")
                .param("price", "60000")
                .param("hubs", "1")
                .param("command", "SAVE")
                .param("token", key()))
        .andExpect(status().is3xxRedirection());
    mvc.perform(
            post("/brand")
                .with(user("admin"))
                .with(csrf())
                .param("id", "" + brand)
                .param("version", "0")
                .param("command", "ARCHIVE")
                .param("token", key()))
        .andExpect(status().is3xxRedirection());
    assertEquals(
        "ARCHIVED",
        db.read(c -> one(c, "select status from items where id=?", item).get("status")));
    assertEquals(
        50000L,
        db.read(
                c ->
                    ((Number)
                            one(c, "select price from order_lines where order_id=?", order)
                                .get("price"))
                        .longValue())
            .longValue());
    assertEquals(
        csv,
        mvc.perform(get(report + "/csv").with(user("manager")))
            .andReturn()
            .getResponse()
            .getContentAsString(java.nio.charset.StandardCharsets.UTF_8));
  }
}
