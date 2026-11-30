package vn.edu.tdtu.saigonbite.persistence.repository;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import java.sql.*;
import java.util.*;

public final class SqliteRefundRequestRepository implements RefundRequestRepository {
  public Map<String, Object> findOrderAction(Connection c, Object... args) throws SQLException {
    return one(c, "select id from refunds where payment_id=?", args);
  }

  public int writeOrderAction(Connection c, Object... args) throws SQLException {
    return exec(c, "insert into refunds(payment_id,reason,amount) values(?,?,?)", args);
  }

  public Map<String, Object> findRefund(Connection c, Object... args) throws SQLException {
    return one(c, "select * from refunds where id=?", args);
  }

  public int writeRefund(Connection c, Object... args) throws SQLException {
    return exec(c, "update refunds set status='APPROVED' where id=?", args);
  }

  public int writeRefund2(Connection c, Object... args) throws SQLException {
    return exec(c, "update refunds set status=?,completed_at=? where id=?", args);
  }

  public List<Map<String, Object>> listDashboard(Connection c, Object... args) throws SQLException {
    return rows(
        c,
        "select r.*,p.order_id from refunds r join payments p on p.id=r.payment_id order by r.id"
            + " desc",
        args);
  }
}
