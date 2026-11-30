package vn.edu.tdtu.saigonbite.persistence.repository;

import java.sql.*;
import java.util.*;

public interface ReportQueryRepository {
  Map<String, Object> findReport(Connection c, Object... args) throws SQLException;

  Map<String, Object> findReport2(Connection c, Object... args) throws SQLException;

  List<Map<String, Object>> listReport(Connection c, Object... args) throws SQLException;

  List<Map<String, Object>> listReport2(Connection c, Object... args) throws SQLException;

  List<Map<String, Object>> listReport3(Connection c, Object... args) throws SQLException;

  List<Map<String, Object>> listReport4(Connection c, Object... args) throws SQLException;

  int writeReport(Connection c, Object... args) throws SQLException;
}
