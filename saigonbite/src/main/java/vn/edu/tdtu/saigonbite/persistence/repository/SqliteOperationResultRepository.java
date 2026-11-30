package vn.edu.tdtu.saigonbite.persistence.repository;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import java.sql.*;
import java.util.*;

public final class SqliteOperationResultRepository implements OperationResultRepository {
  public Map<String, Object> findAction(Connection c, Object... args) throws SQLException {
    return one(c, "select * from operation_results where account_id=? and request_id=?", args);
  }

  public int writeAction(Connection c, Object... args) throws SQLException {
    return exec(c, "insert into operation_results values(?,?,?,?)", args);
  }
}
