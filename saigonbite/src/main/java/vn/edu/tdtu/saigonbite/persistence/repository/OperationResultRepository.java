package vn.edu.tdtu.saigonbite.persistence.repository;

import java.sql.*;
import java.util.*;

public interface OperationResultRepository {
  Map<String, Object> findAction(Connection c, Object... args) throws SQLException;

  int writeAction(Connection c, Object... args) throws SQLException;
}
