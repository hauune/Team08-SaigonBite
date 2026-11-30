package vn.edu.tdtu.saigonbite.persistence.repository;

import java.sql.*;
import java.util.*;

public interface PaymentRepository {
  Map<String, Object> findQuote(Connection c, Object... args) throws SQLException;

  int writeAccept(Connection c, Object... args) throws SQLException;

  int writeAccept2(Connection c, Object... args) throws SQLException;

  int writeDelivery(Connection c, Object... args) throws SQLException;

  Map<String, Object> findRefund(Connection c, Object... args) throws SQLException;

  int writeRefund(Connection c, Object... args) throws SQLException;
}
