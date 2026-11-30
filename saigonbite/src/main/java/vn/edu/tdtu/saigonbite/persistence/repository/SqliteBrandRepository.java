package vn.edu.tdtu.saigonbite.persistence.repository;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import java.sql.*;
import java.util.*;

public final class SqliteBrandRepository implements BrandRepository {
  public int writeBrand(Connection c, Object... args) throws SQLException {
    return exec(
        c,
        "update brands set status='ARCHIVED',version=version+1 where id=? and version=? and"
            + " status='ACTIVE'",
        args);
  }

  public int writeBrand2(Connection c, Object... args) throws SQLException {
    return exec(c, "insert into brands(name,name_key,description) values(?,?,?)", args);
  }

  public int writeBrand3(Connection c, Object... args) throws SQLException {
    return exec(
        c,
        "update brands set name=?,name_key=?,description=?,version=version+1 where id=? and"
            + " version=? and status='ACTIVE'",
        args);
  }

  public Map<String, Object> findItem(Connection c, Object... args) throws SQLException {
    return one(c, "select id from brands where id=? and status='ACTIVE'", args);
  }

  public List<Map<String, Object>> listDashboard(Connection c, Object... args) throws SQLException {
    return rows(c, "select * from brands order by id", args);
  }
}
