package vn.edu.tdtu.saigonbite.persistence.repository;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import java.sql.*;
import java.util.*;

public final class SqliteVoucherRepository implements VoucherRepository {
  public Map<String, Object> findCalculate(Connection c, Object... args) throws SQLException {
    return one(c, "select * from vouchers where code=? collate nocase and status='ACTIVE'", args);
  }
}
