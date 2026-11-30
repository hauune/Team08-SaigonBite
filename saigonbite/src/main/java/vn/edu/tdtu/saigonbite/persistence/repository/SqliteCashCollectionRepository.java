package vn.edu.tdtu.saigonbite.persistence.repository;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import java.sql.*;
import java.util.*;

public final class SqliteCashCollectionRepository implements CashCollectionRepository {
  public int writeDelivery(Connection c, Object... args) throws SQLException {
    return exec(
        c,
        "insert into cash_collections(job_id,payment_id,amount,collected_at) values(?,?,?,?)",
        args);
  }

  public List<Map<String, Object>> listHandover(Connection c, Object... args) throws SQLException {
    return rows(
        c,
        "select cc.* from cash_collections cc join jobs j on j.id=cc.job_id join orders o on"
            + " o.id=j.order_id where cc.handover_id is null and o.hub_id=? and j.shipper_id=4",
        args);
  }

  public int writeHandover(Connection c, Object... args) throws SQLException {
    return exec(
        c, "update cash_collections set handover_id=? where id=? and handover_id is null", args);
  }
}
