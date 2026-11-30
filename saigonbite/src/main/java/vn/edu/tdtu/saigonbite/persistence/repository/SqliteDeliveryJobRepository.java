package vn.edu.tdtu.saigonbite.persistence.repository;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import java.sql.*;
import java.util.*;

public final class SqliteDeliveryJobRepository implements DeliveryJobRepository {
  public Map<String, Object> findAction(Connection c, Object... args) throws SQLException {
    return one(c, "select * from jobs where id=?", args);
  }

  public int writeOrderAction(Connection c, Object... args) throws SQLException {
    return exec(c, "insert into jobs(order_id,shipper_id,assigned_at) values(?,4,?)", args);
  }

  public int writeDelivery(Connection c, Object... args) throws SQLException {
    return exec(
        c, "update jobs set status='IN_TRANSIT',picked_up_at=?,version=version+1 where id=?", args);
  }

  public int writeDelivery2(Connection c, Object... args) throws SQLException {
    return exec(
        c,
        "update jobs set status=?,outcome_at=?,reason=?,notes=?,version=version+1 where id=?",
        args);
  }

  public List<Map<String, Object>> listDashboard(Connection c, Object... args) throws SQLException {
    return rows(
        c,
        "select j.*,o.status order_status,o.version"
            + " order_version,o.recipient,o.address,o.phone,o.total,p.method from jobs j join"
            + " orders o on o.id=j.order_id join payments p on p.order_id=o.id where j.shipper_id=?"
            + " order by j.id desc",
        args);
  }
}
