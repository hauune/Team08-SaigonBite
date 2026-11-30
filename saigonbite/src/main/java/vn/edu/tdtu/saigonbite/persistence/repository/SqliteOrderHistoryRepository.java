package vn.edu.tdtu.saigonbite.persistence.repository;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import java.sql.*;
import java.util.*;

public final class SqliteOrderHistoryRepository implements OrderHistoryRepository {
  public int writeHistory(Connection c, Object... args) throws SQLException {
    return exec(
        c,
        "insert into history(order_id,account_id,previous_status,new_status,reason,recorded_at)"
            + " values(?,?,?,?,?,?)",
        args);
  }
}
