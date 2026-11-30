package vn.edu.tdtu.saigonbite.persistence.repository;

import java.sql.*;
import java.util.*;

public interface VoucherUsageRepository {
  Map<String, Object> findCalculate(Connection c, Object... args) throws SQLException;

  Map<String, Object> findCalculate2(Connection c, Object... args) throws SQLException;

  int writeAccept(Connection c, Object... args) throws SQLException;

  int writeAccept2(Connection c, Object... args) throws SQLException;
}
