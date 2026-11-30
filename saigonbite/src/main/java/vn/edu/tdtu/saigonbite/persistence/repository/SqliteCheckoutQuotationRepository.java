package vn.edu.tdtu.saigonbite.persistence.repository;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import java.sql.*;
import java.util.*;

public final class SqliteCheckoutQuotationRepository implements CheckoutQuotationRepository {
  public int writeQuote(Connection c, Object... args) throws SQLException {
    return exec(
        c,
        "insert into quotations(id,customer_id,order_id,reviewed_version,payload,method,created_at)"
            + " values(?,?,?,?,?,?,?)",
        args);
  }

  public Map<String, Object> findQuotation(Connection c, Object... args) throws SQLException {
    return one(c, "select * from quotations where id=? and customer_id=?", args);
  }

  public Map<String, Object> findSimulate(Connection c, Object... args) throws SQLException {
    return one(
        c,
        "select * from quotations where id=? and customer_id=? and status='OPEN' and order_id is"
            + " null",
        args);
  }

  public int writeSimulate(Connection c, Object... args) throws SQLException {
    return exec(c, "update quotations set method=?,outcome=? where id=?", args);
  }

  public int writeAccept(Connection c, Object... args) throws SQLException {
    return exec(c, "update quotations set status='ACCEPTED',accepted_order_id=? where id=?", args);
  }
}
