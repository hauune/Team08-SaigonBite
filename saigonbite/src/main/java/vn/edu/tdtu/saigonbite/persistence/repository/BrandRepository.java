package vn.edu.tdtu.saigonbite.persistence.repository;

import java.sql.*;
import java.util.*;

public interface BrandRepository {
  int writeBrand(Connection c, Object... args) throws SQLException;

  int writeBrand2(Connection c, Object... args) throws SQLException;

  int writeBrand3(Connection c, Object... args) throws SQLException;

  Map<String, Object> findItem(Connection c, Object... args) throws SQLException;

  List<Map<String, Object>> listDashboard(Connection c, Object... args) throws SQLException;
}
