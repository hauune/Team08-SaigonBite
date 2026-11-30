package vn.edu.tdtu.saigonbite.persistence.repository;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import java.sql.*;
import java.util.*;

public final class SqliteHubRepository implements HubRepository {
  public Map<String, Object> findCalculate(Connection c, Object... args) throws SQLException {
    return one(c, "select * from hubs where id=? and status='ACTIVE'", args);
  }

  public Map<String, Object> findItem(Connection c, Object... args) throws SQLException {
    return one(c, "select id from hubs where id=? and status='ACTIVE'", args);
  }

  public List<Map<String, Object>> listDashboard(Connection c, Object... args) throws SQLException {
    return rows(c, "select * from hubs", args);
  }

  public Map<String, Object> findDashboard(Connection c, Object... args) throws SQLException {
    return one(c, "select * from hubs where id=?", args);
  }
}
