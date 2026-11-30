package vn.edu.tdtu.saigonbite.persistence.repository;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import java.sql.*;
import java.util.*;

public final class SqliteAccountRepository implements AccountRepository {
  public Map<String, Object> findActor(Connection c, Object... args) throws SQLException {
    return one(c, "select * from accounts where username=? and status='ACTIVE'", args);
  }
}
