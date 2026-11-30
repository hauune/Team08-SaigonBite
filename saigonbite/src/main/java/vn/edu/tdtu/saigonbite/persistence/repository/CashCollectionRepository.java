package vn.edu.tdtu.saigonbite.persistence.repository;

import java.sql.*;
import java.util.*;

public interface CashCollectionRepository {
  int writeDelivery(Connection c, Object... args) throws SQLException;

  List<Map<String, Object>> listHandover(Connection c, Object... args) throws SQLException;

  int writeHandover(Connection c, Object... args) throws SQLException;
}
