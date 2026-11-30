package vn.edu.tdtu.saigonbite.persistence.repository;

import java.sql.*;
import java.util.*;

public interface CheckoutQuotationRepository {
  int writeQuote(Connection c, Object... args) throws SQLException;

  Map<String, Object> findQuotation(Connection c, Object... args) throws SQLException;

  Map<String, Object> findSimulate(Connection c, Object... args) throws SQLException;

  int writeSimulate(Connection c, Object... args) throws SQLException;

  int writeAccept(Connection c, Object... args) throws SQLException;
}
