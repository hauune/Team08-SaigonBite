package vn.edu.tdtu.saigonbite.persistence.repository;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import java.sql.*;
import java.util.*;

public final class SqliteHubOfferingRepository implements HubOfferingRepository {
  public Map<String, Object> findCalculate(Connection c, Object... args) throws SQLException {
    return one(
        c,
        "select o.id,i.name,i.price from offerings o join items i on i.id=o.item_id join brands b"
            + " on b.id=i.brand_id where o.id=? and o.hub_id=? and o.available=1 and"
            + " i.status='ACTIVE' and b.status='ACTIVE'",
        args);
  }

  public int writeItem(Connection c, Object... args) throws SQLException {
    return exec(c, "update offerings set available=0 where item_id=?", args);
  }

  public int writeItem2(Connection c, Object... args) throws SQLException {
    return exec(
        c,
        "insert into offerings(item_id,hub_id,available) values(?,?,1) on conflict(item_id,hub_id)"
            + " do update set available=1",
        args);
  }

  public List<Map<String, Object>> listDashboard(Connection c, Object... args) throws SQLException {
    return rows(
        c,
        "select f.id,i.name,i.description,i.price,b.name brand from offerings f join items i on"
            + " i.id=f.item_id join brands b on b.id=i.brand_id where f.hub_id=? and f.available=1"
            + " and i.status='ACTIVE' and b.status='ACTIVE'",
        args);
  }

  public List<Map<String, Object>> listDashboard2(Connection c, Object... args)
      throws SQLException {
    return rows(c, "select * from offerings where available=1", args);
  }
}
