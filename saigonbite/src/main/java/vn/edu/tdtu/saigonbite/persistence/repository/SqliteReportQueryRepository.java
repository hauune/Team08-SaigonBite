package vn.edu.tdtu.saigonbite.persistence.repository;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import java.sql.*;
import java.util.*;

public final class SqliteReportQueryRepository implements ReportQueryRepository {
  public Map<String, Object> findReport(Connection c, Object... args) throws SQLException {
    return one(c, "select id from hubs where id=?", args);
  }

  public Map<String, Object> findReport2(Connection c, Object... args) throws SQLException {
    return one(c, "select name from hubs where id=?", args);
  }

  public List<Map<String, Object>> listReport(Connection c, Object... args) throws SQLException {
    return rows(
        c,
        "select h.*, (select count(*) from orders o where o.hub_id=h.id and o.status in"
            + " ('PLACED','CONFIRMED','PREPARING','READY')) active from hubs h where (? is null or"
            + " h.id=?)",
        args);
  }

  public List<Map<String, Object>> listReport2(Connection c, Object... args) throws SQLException {
    return rows(
        c,
        "select * from orders where status='DELIVERED' and completed_at>=? and completed_at<? and"
            + " (? is null or hub_id=?)",
        args);
  }

  public List<Map<String, Object>> listReport3(Connection c, Object... args) throws SQLException {
    return rows(
        c,
        "select r.* from refunds r join payments p on p.id=r.payment_id join orders o on"
            + " o.id=p.order_id where r.status='COMPLETED' and r.completed_at>=? and"
            + " r.completed_at<? and (? is null or o.hub_id=?)",
        args);
  }

  public List<Map<String, Object>> listReport4(Connection c, Object... args) throws SQLException {
    return rows(
        c,
        "select j.* from jobs j join orders o on o.id=j.order_id where j.status in"
            + " ('DELIVERED','FAILED') and j.outcome_at>=? and j.outcome_at<? and (? is null or"
            + " o.hub_id=?)",
        args);
  }

  public int writeReport(Connection c, Object... args) throws SQLException {
    return exec(c, "insert into report_snapshots values(?,?,?,?,?,?)", args);
  }
}
