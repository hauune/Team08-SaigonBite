package vn.edu.tdtu.saigonbite.persistence.repository;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import java.sql.*;
import java.util.*;

public final class SqliteOrderRepository implements OrderRepository {
  public Map<String, Object> findAction(Connection c, Object... args) throws SQLException {
    return one(c, "select * from orders where id=?", args);
  }

  public Map<String, Object> findCalculate(Connection c, Object... args) throws SQLException {
    return one(
        c,
        "select count(*) n from orders where hub_id=? and status in"
            + " ('PLACED','CONFIRMED','PREPARING','READY') and id<>?",
        args);
  }

  public long createAccept(Connection c, Object... args) throws SQLException {
    return insert(
        c,
        "insert into"
            + " orders(customer_id,hub_id,recipient,phone,address,latitude,longitude,subtotal,quiet_discount,voucher_discount,fee,total,placed_at)"
            + " values(?,?,?,?,?,?,?,?,?,?,?,?,?)",
        args);
  }

  public int writeAccept(Connection c, Object... args) throws SQLException {
    return exec(
        c,
        "update orders set"
            + " recipient=?,phone=?,address=?,latitude=?,longitude=?,subtotal=?,quiet_discount=?,voucher_discount=?,fee=?,total=?,version=version+1"
            + " where id=?",
        args);
  }

  public int writeOrderAction(Connection c, Object... args) throws SQLException {
    return exec(c, "update orders set status=?,version=version+1 where id=?", args);
  }

  public int writeDelivery(Connection c, Object... args) throws SQLException {
    return exec(c, "update orders set status=?,version=version+1,completed_at=? where id=?", args);
  }

  public List<Map<String, Object>> listDashboard(Connection c, Object... args) throws SQLException {
    return rows(
        c,
        "select o.*,p.method,p.status payment_status,p.amount from orders o join payments p on"
            + " p.order_id=o.id where (?='CUSTOMER' and o.customer_id=?) or (?='KITCHEN' and"
            + " o.hub_id=?) order by o.id desc",
        args);
  }

  public Map<String, Object> findDashboard(Connection c, Object... args) throws SQLException {
    return one(c, "select * from orders where id=? and customer_id=? and status='PLACED'", args);
  }
}
