package vn.edu.tdtu.saigonbite.persistence.repository;

import java.sql.*;
import java.util.*;

public interface HubOfferingRepository {
  Map<String, Object> findCalculate(Connection c, Object... args) throws SQLException;

  int writeItem(Connection c, Object... args) throws SQLException;

  int writeItem2(Connection c, Object... args) throws SQLException;

  List<Map<String, Object>> listDashboard(Connection c, Object... args) throws SQLException;

  List<Map<String, Object>> listDashboard2(Connection c, Object... args) throws SQLException;
}
