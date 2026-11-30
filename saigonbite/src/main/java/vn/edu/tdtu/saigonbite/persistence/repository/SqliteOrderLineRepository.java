package vn.edu.tdtu.saigonbite.persistence.repository;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import java.sql.*;
import java.util.*;

public final class SqliteOrderLineRepository implements OrderLineRepository {
  public int writeAccept(Connection c, Object... args) throws SQLException {
    return exec(c, "delete from order_lines where order_id=?", args);
  }

  public int writeAccept2(Connection c, Object... args) throws SQLException {
    return exec(
        c,
        "insert into order_lines(order_id,offering_id,name,price,quantity) values(?,?,?,?,?)",
        args);
  }

  public Map<String, Object> findOrderAction(Connection c, Object... args) throws SQLException {
    return one(
        c,
        "select count(*) n from order_lines l join offerings f on f.id=l.offering_id join items i"
            + " on i.id=f.item_id join brands b on b.id=i.brand_id where l.order_id=? and"
            + " (f.available=0 or i.status<>'ACTIVE' or b.status<>'ACTIVE')",
        args);
  }

  public List<Map<String, Object>> listDashboard(Connection c, Object... args) throws SQLException {
    return rows(c, "select * from order_lines where order_id=?", args);
  }
}
