package vn.edu.tdtu.saigonbite.persistence.repository;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import java.sql.*;
import java.util.*;

public final class SqliteRefundAttemptRepository implements RefundAttemptRepository {
  public int writeRefund(Connection c, Object... args) throws SQLException {
    return exec(
        c, "insert into refund_attempts(refund_id,outcome,recorded_at) values(?,?,?)", args);
  }
}
