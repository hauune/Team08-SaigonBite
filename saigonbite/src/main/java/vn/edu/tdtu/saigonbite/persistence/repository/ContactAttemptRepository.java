package vn.edu.tdtu.saigonbite.persistence.repository;

import java.sql.*;
import java.util.*;

public interface ContactAttemptRepository {
  List<Map<String, Object>> listDelivery(Connection c, Object... args) throws SQLException;

  int writeContact(Connection c, Object... args) throws SQLException;
}
