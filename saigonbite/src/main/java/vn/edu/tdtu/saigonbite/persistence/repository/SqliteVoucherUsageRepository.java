package vn.edu.tdtu.saigonbite.persistence.repository;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import java.sql.*;
import java.util.*;

public final class SqliteVoucherUsageRepository implements VoucherUsageRepository {
  public Map<String, Object> findCalculate(Connection c, Object... args) throws SQLException {
    return one(c, "select count(*) n from voucher_usage where voucher_id=?", args);
  }

  public Map<String, Object> findCalculate2(Connection c, Object... args) throws SQLException {
    return one(c, "select id from voucher_usage where voucher_id=? and order_id=?", args);
  }

  public int writeAccept(Connection c, Object... args) throws SQLException {
    return exec(c, "update voucher_usage set status='REMOVED' where order_id=?", args);
  }

  public int writeAccept2(Connection c, Object... args) throws SQLException {
    return exec(
        c,
        "insert into voucher_usage(order_id,voucher_id,discount) values(?,?,?) on"
            + " conflict(order_id,voucher_id) do update set"
            + " discount=excluded.discount,status='APPLIED'",
        args);
  }
}
