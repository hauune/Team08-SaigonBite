package vn.edu.tdtu.saigonbite.persistence.repository;

import java.sql.*;
import java.util.*;

public interface MenuItemRepository {
  int writeBrand(Connection c, Object... args) throws SQLException;

  int writeItem(Connection c, Object... args) throws SQLException;

  long createItem(Connection c, Object... args) throws SQLException;

  int writeItem2(Connection c, Object... args) throws SQLException;

  List<Map<String, Object>> listDashboard(Connection c, Object... args) throws SQLException;
}
