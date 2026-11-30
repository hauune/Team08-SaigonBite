package vn.edu.tdtu.saigonbite.persistence.repository;

import java.sql.*;
import java.util.*;

public interface DeliveryJobRepository {
  Map<String, Object> findAction(Connection c, Object... args) throws SQLException;

  int writeOrderAction(Connection c, Object... args) throws SQLException;

  int writeDelivery(Connection c, Object... args) throws SQLException;

  int writeDelivery2(Connection c, Object... args) throws SQLException;

  List<Map<String, Object>> listDashboard(Connection c, Object... args) throws SQLException;
}
