package vn.edu.tdtu.saigonbite.persistence.repository;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import java.sql.*;
import java.util.*;

public final class SqliteMenuItemRepository implements MenuItemRepository {
  public int writeBrand(Connection c, Object... args) throws SQLException {
    return exec(
        c,
        "update items set status='ARCHIVED',version=version+1 where brand_id=? and status='ACTIVE'",
        args);
  }

  public int writeItem(Connection c, Object... args) throws SQLException {
    return exec(
        c,
        "update items set status='ARCHIVED',version=version+1 where id=? and version=? and"
            + " status='ACTIVE'",
        args);
  }

  public long createItem(Connection c, Object... args) throws SQLException {
    return insert(
        c, "insert into items(brand_id,name,name_key,description,price) values(?,?,?,?,?)", args);
  }

  public int writeItem2(Connection c, Object... args) throws SQLException {
    return exec(
        c,
        "update items set name=?,name_key=?,description=?,price=?,version=version+1 where id=? and"
            + " brand_id=? and version=? and status='ACTIVE'",
        args);
  }

  public List<Map<String, Object>> listDashboard(Connection c, Object... args) throws SQLException {
    return rows(c, "select i.*,b.name brand from items i join brands b on b.id=i.brand_id", args);
  }
}
