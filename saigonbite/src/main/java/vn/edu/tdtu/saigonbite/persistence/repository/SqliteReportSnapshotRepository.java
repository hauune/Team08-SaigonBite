package vn.edu.tdtu.saigonbite.persistence.repository;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import java.sql.*;
import java.util.*;

public final class SqliteReportSnapshotRepository implements ReportSnapshotRepository {
  public Map<String, Object> findSnapshot(Connection c, Object... args) throws SQLException {
    return one(c, "select * from report_snapshots where id=? and account_id=?", args);
  }

  public List<Map<String, Object>> listDashboard(Connection c, Object... args) throws SQLException {
    return rows(
        c, "select * from report_snapshots where account_id=? order by generated_at desc", args);
  }
}
