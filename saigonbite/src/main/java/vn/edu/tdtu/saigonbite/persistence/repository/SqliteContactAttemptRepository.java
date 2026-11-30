package vn.edu.tdtu.saigonbite.persistence.repository;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import java.sql.*;
import java.util.*;

public final class SqliteContactAttemptRepository implements ContactAttemptRepository {
  public List<Map<String, Object>> listDelivery(Connection c, Object... args) throws SQLException {
    return rows(
        c,
        "select * from contacts where job_id=? and voided_at is null and outcome='UNSUCCESSFUL' and"
            + " attempted_at>=? and attempted_at<=? order by attempted_at",
        args);
  }

  public int writeContact(Connection c, Object... args) throws SQLException {
    return exec(
        c,
        "insert into contacts(job_id,account_id,outcome,attempted_at) values(?,?,'UNSUCCESSFUL',?)",
        args);
  }
}
