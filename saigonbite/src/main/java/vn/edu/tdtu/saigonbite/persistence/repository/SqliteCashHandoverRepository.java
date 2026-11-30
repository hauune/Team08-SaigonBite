package vn.edu.tdtu.saigonbite.persistence.repository;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import java.sql.*;
import java.util.*;

public final class SqliteCashHandoverRepository implements CashHandoverRepository {
  public long createHandover(Connection c, Object... args) throws SQLException {
    return insert(
        c,
        "insert into handovers(shipper_id,hub_id,staff_id,amount,recorded_at) values(4,?,?,?,?)",
        args);
  }
}
