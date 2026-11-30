package vn.edu.tdtu.saigonbite.persistence;

import java.nio.file.*;
import java.sql.*;
import java.time.Instant;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class Store {
  private final String url;

  public Store(@Value("${saigonbite.database}") String file) throws Exception {
    Path p = Path.of(file).toAbsolutePath();
    Files.createDirectories(p.getParent());
    url = "jdbc:sqlite:" + p;
    try (Connection c = open()) {
      for (String sql :
          new String(
                  Store.class.getResourceAsStream("/schema.sql").readAllBytes(),
                  java.nio.charset.StandardCharsets.UTF_8)
              .split(";")) if (!sql.isBlank()) c.createStatement().execute(sql);
    }
    write(
        c -> {
          if (one(c, "select count(*) n from accounts").get("n").toString().equals("0")) seed(c);
          ensureDistrict7Kitchen(c);
          return null;
        });
  }

  public Connection open() throws SQLException {
    Connection c = DriverManager.getConnection(url);
    c.createStatement().execute("PRAGMA foreign_keys=ON");
    c.createStatement().execute("PRAGMA busy_timeout=10000");
    return c;
  }

  public interface Work<T> {
    T run(Connection c) throws Exception;
  }

  public <T> T write(Work<T> work) {
    try (Connection c = open()) {
      c.createStatement().execute("BEGIN IMMEDIATE");
      try {
        T value = work.run(c);
        c.createStatement().execute("COMMIT");
        return value;
      } catch (Exception e) {
        c.createStatement().execute("ROLLBACK");
        throw e;
      }
    } catch (Exception e) {
      throw error(e);
    }
  }

  public <T> T read(Work<T> work) {
    try (Connection c = open()) {
      c.setAutoCommit(false);
      T v = work.run(c);
      c.commit();
      return v;
    } catch (Exception e) {
      throw error(e);
    }
  }

  private RuntimeException error(Exception e) {
    return e instanceof IllegalArgumentException a
        ? a
        : new IllegalStateException("Database operation failed. No partial changes were saved.", e);
  }

  public static List<Map<String, Object>> rows(Connection c, String sql, Object... args)
      throws SQLException {
    try (PreparedStatement s = c.prepareStatement(sql)) {
      bind(s, args);
      try (ResultSet r = s.executeQuery()) {
        List<Map<String, Object>> out = new ArrayList<>();
        while (r.next()) {
          Map<String, Object> row = new LinkedHashMap<>();
          for (int i = 1; i <= r.getMetaData().getColumnCount(); i++)
            row.put(r.getMetaData().getColumnLabel(i), r.getObject(i));
          out.add(row);
        }
        return out;
      }
    }
  }

  public static Map<String, Object> one(Connection c, String sql, Object... args)
      throws SQLException {
    var r = rows(c, sql, args);
    return r.isEmpty() ? new LinkedHashMap<>() : r.get(0);
  }

  public static long insert(Connection c, String sql, Object... args) throws SQLException {
    try (PreparedStatement s = c.prepareStatement(sql)) {
      bind(s, args);
      s.executeUpdate();
    }
    return ((Number) one(c, "select last_insert_rowid() id").get("id")).longValue();
  }

  public static int exec(Connection c, String sql, Object... args) throws SQLException {
    try (PreparedStatement s = c.prepareStatement(sql)) {
      bind(s, args);
      return s.executeUpdate();
    }
  }

  private static void bind(PreparedStatement s, Object[] args) throws SQLException {
    for (int i = 0; i < args.length; i++) s.setObject(i + 1, args[i]);
  }

  private void ensureDistrict7Kitchen(Connection c) throws Exception {
    // Add the demo account to both fresh and existing databases without resetting data.
    if (!one(c, "select id from accounts where username=?", "kitchen7").isEmpty()) return;
    var hub = one(c, "select id from hubs where name=?", "District 7 Hub");
    if (hub.isEmpty()) return;
    exec(
        c,
        "insert into accounts(username,password_hash,name,role,customer_type,hub_id)"
            + " values(?,?,?,?,?,?)",
        "kitchen7",
        new BCryptPasswordEncoder().encode("Demo123!"),
        "Lan Nguyen",
        "KITCHEN",
        "",
        hub.get("id"));
  }

  private void seed(Connection c) throws Exception {
    String hash = new BCryptPasswordEncoder().encode("Demo123!");
    String[][] users = {
      {"local", "Linh Nguyen", "CUSTOMER", "LOCAL"},
      {"tourist", "Alex Morgan", "CUSTOMER", "TOURIST"},
      {"kitchen", "Minh Tran", "KITCHEN", ""},
      {"shipper", "Bao Le", "SHIPPER", ""},
      {"admin", "Hau Nguyen", "ADMIN", ""},
      {"manager", "Huy Chau", "MANAGER", ""},
      {"office", "Hien Huynh", "OFFICE", ""}
    };
    for (var u : users)
      exec(
          c,
          "insert into accounts(username,password_hash,name,role,customer_type,hub_id)"
              + " values(?,?,?,?,?,1)",
          u[0],
          hash,
          u[1],
          u[2],
          u[3]);
    exec(
        c,
        "insert into hubs(name,address,latitude,longitude,capacity) values('District 1 Hub','Ben"
            + " Nghe, Ho Chi Minh City',10.7769,106.7009,25),('District 7 Hub','Tan Phong, Ho Chi"
            + " Minh City',10.7325,106.7218,25)");
    exec(
        c,
        "insert into brands(name,name_key,description) values('Saigon Kitchen','saigon"
            + " kitchen','Vietnamese favourites, cooked fresh.'),('Green Bowl','green bowl','Fresh"
            + " bowls and plant-forward comfort food.')");
    exec(
        c,
        "insert into items(brand_id,name,name_key,description,price) values(1,'Grilled pork"
            + " rice','grilled pork rice','Broken rice, grilled pork and pickled"
            + " vegetables.',55000),(1,'Beef pho','beef pho','Slow-simmered broth, rice noodles and"
            + " fresh herbs.',65000),(2,'Tofu rice bowl','tofu rice bowl','Golden tofu, seasonal"
            + " vegetables and sesame dressing.',49000),(2,'Lemongrass chicken bowl','lemongrass"
            + " chicken bowl','Fragrant chicken with greens and jasmine rice.',59000)");
    exec(
        c, "insert into offerings(item_id,hub_id) select i.id,h.id from items i cross join hubs h");
    exec(
        c,
        "insert into vouchers(code,kind,value,minimum,usage_limit,valid_until)"
            + " values('WELCOME10','PERCENTAGE',10,50000,100,'2099-01-01T00:00:00Z'),('SAIGON20','FIXED',20000,100000,100,'2099-01-01T00:00:00Z')");
    exec(
        c,
        "insert into audit(account_id,action,details,recorded_at) values(5,'DEMO_SEED','Synthetic"
            + " demo accounts and catalogue; no real customer records',?)",
        Instant.now().toString());
  }
}
