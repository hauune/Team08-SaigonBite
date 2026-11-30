package vn.edu.tdtu.saigonbite.persistence.repository;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import java.sql.*;
import java.util.*;

public final class SqlitePaymentRepository implements PaymentRepository {
  public Map<String, Object> findQuote(Connection c, Object... args) throws SQLException {
    return one(c, "select * from payments where order_id=?", args);
  }

  public int writeAccept(Connection c, Object... args) throws SQLException {
    return exec(
        c, "insert into payments(order_id,method,status,amount,paid_at) values(?,?,?,?,?)", args);
  }

  public int writeAccept2(Connection c, Object... args) throws SQLException {
    return exec(c, "update payments set amount=? where order_id=?", args);
  }

  public int writeDelivery(Connection c, Object... args) throws SQLException {
    return exec(c, "update payments set status='PAID',paid_at=? where id=?", args);
  }

  public Map<String, Object> findRefund(Connection c, Object... args) throws SQLException {
    return one(c, "select * from payments where id=?", args);
  }

  public int writeRefund(Connection c, Object... args) throws SQLException {
    return exec(c, "update payments set refunded=refunded+? where id=?", args);
  }
}
