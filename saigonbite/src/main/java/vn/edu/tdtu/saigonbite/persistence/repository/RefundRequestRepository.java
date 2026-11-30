package vn.edu.tdtu.saigonbite.persistence.repository;

import java.sql.*;
import java.util.*;

public interface RefundRequestRepository {
  Map<String, Object> findOrderAction(Connection c, Object... args) throws SQLException;

  int writeOrderAction(Connection c, Object... args) throws SQLException;

  Map<String, Object> findRefund(Connection c, Object... args) throws SQLException;

  int writeRefund(Connection c, Object... args) throws SQLException;

  int writeRefund2(Connection c, Object... args) throws SQLException;

  List<Map<String, Object>> listDashboard(Connection c, Object... args) throws SQLException;
}
