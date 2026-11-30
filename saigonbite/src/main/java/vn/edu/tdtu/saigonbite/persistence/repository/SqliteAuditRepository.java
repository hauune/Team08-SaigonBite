package vn.edu.tdtu.saigonbite.persistence.repository;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import java.sql.*;
import java.util.*;

public final class SqliteAuditRepository implements AuditRepository {
  public int writeAudit(Connection c, Object... args) throws SQLException {
    return exec(
        c, "insert into audit(account_id,action,details,recorded_at) values(?,?,?,?)", args);
  }

  public List<Map<String, Object>> listDashboard(Connection c, Object... args) throws SQLException {
    return rows(c, "select * from audit order by id desc limit 12", args);
  }
}
