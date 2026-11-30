package vn.edu.tdtu.saigonbite.persistence.repository;

import java.sql.*;
import java.util.*;

public interface OrderLineRepository {
  int writeAccept(Connection c, Object... args) throws SQLException;

  int writeAccept2(Connection c, Object... args) throws SQLException;

  Map<String, Object> findOrderAction(Connection c, Object... args) throws SQLException;

  List<Map<String, Object>> listDashboard(Connection c, Object... args) throws SQLException;
}
