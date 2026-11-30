package vn.edu.tdtu.saigonbite;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.nio.file.Files;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class PageTest {
  @DynamicPropertySource
  static void database(DynamicPropertyRegistry r) {
    r.add(
        "saigonbite.database",
        () -> {
          try {
            return Files.createTempDirectory("saigonbite-pages").resolve("test.db").toString();
          } catch (Exception e) {
            throw new RuntimeException(e);
          }
        });
  }

  @Autowired MockMvc mvc;
  @Autowired vn.edu.tdtu.saigonbite.application.DemoService svc;

  @Test
  void populatedOrderKitchenAndShipperPagesRender() throws Exception {
    var cart =
        new vn.edu.tdtu.saigonbite.domain.Cart(
            1,
            java.util.Map.of(1L, 1),
            "Fixture",
            "0901234567",
            "Synthetic address",
            10.7800,
            106.7050,
            "",
            null,
            0);
    String q = svc.quote("local", cart);
    svc.simulate("local", q, "COD", "SUCCESS");
    long id = svc.accept("local", q, java.util.UUID.randomUUID().toString());
    mvc.perform(get("/").with(user("local"))).andExpect(status().isOk());
    mvc.perform(get("/").param("edit", "" + id).with(user("local"))).andExpect(status().isOk());
    for (int i = 0; i < 4; i++)
      svc.orderAction(
          "kitchen",
          id,
          i,
          new String[] {"CONFIRM", "PREPARE", "READY", "ASSIGN"}[i],
          "",
          java.util.UUID.randomUUID().toString());
    mvc.perform(get("/").with(user("kitchen"))).andExpect(status().isOk());
    mvc.perform(get("/").with(user("shipper"))).andExpect(status().isOk());
  }

  @Test
  void loginAndEveryRolePageRender() throws Exception {
    mvc.perform(get("/login")).andExpect(status().isOk());
    for (String name :
        new String[] {
          "local", "tourist", "kitchen", "kitchen7", "shipper", "admin", "manager", "office"
        }) mvc.perform(get("/").with(user(name))).andExpect(status().isOk());
    mvc.perform(get("/").with(user("kitchen7")))
        .andExpect(
            content()
                .string(
                    org.hamcrest.Matchers.containsString("Kitchen order queue · District 7 Hub")));
    mvc.perform(get("/images/saigonbite.png"))
        .andExpect(status().isOk())
        .andExpect(content().contentType("image/png"));
  }

  @Test
  void loginRequiredAndCsrfCannotBeBypassed() throws Exception {
    mvc.perform(get("/")).andExpect(status().is3xxRedirection());
    mvc.perform(post("/brand").with(user("admin"))).andExpect(status().isForbidden());
  }

  @Test
  void quoteAndReportTemplatesRender() throws Exception {
    var result =
        mvc.perform(
                post("/quote")
                    .with(user("local"))
                    .with(csrf())
                    .param("hubId", "1")
                    .param("qty_1", "1")
                    .param("recipient", "Test")
                    .param("phone", "0901234567")
                    .param("address", "Test address")
                    .param("latitude", "10.7800")
                    .param("longitude", "106.7050"))
            .andExpect(status().is3xxRedirection())
            .andReturn();
    mvc.perform(get(result.getResponse().getRedirectedUrl()).with(user("local")))
        .andExpect(status().isOk());
    var report =
        mvc.perform(post("/report").with(user("manager")).with(csrf()).param("type", "WORKLOAD"))
            .andExpect(status().is3xxRedirection())
            .andReturn();
    mvc.perform(get(report.getResponse().getRedirectedUrl()).with(user("manager")))
        .andExpect(status().isOk());
  }
}
