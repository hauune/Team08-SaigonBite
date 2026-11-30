package vn.edu.tdtu.saigonbite.persistence.repository;

import java.sql.*;
import java.util.*;

public interface OrderRepository {
  Map<String, Object> findAction(Connection c, Object... args) throws SQLException;

  Map<String, Object> findCalculate(Connection c, Object... args) throws SQLException;

  long createAccept(Connection c, Object... args) throws SQLException;

  int writeAccept(Connection c, Object... args) throws SQLException;

  int writeOrderAction(Connection c, Object... args) throws SQLException;

  int writeDelivery(Connection c, Object... args) throws SQLException;

  List<Map<String, Object>> listDashboard(Connection c, Object... args) throws SQLException;

  Map<String, Object> findDashboard(Connection c, Object... args) throws SQLException;
}
