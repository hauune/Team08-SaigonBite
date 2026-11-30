package vn.edu.tdtu.saigonbite.persistence.repository;

import java.sql.*;
import java.util.*;

public interface HubRepository {
  Map<String, Object> findCalculate(Connection c, Object... args) throws SQLException;

  Map<String, Object> findItem(Connection c, Object... args) throws SQLException;

  List<Map<String, Object>> listDashboard(Connection c, Object... args) throws SQLException;

  Map<String, Object> findDashboard(Connection c, Object... args) throws SQLException;
}
