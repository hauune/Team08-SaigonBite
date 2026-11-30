package vn.edu.tdtu.saigonbite.persistence.repository;

import java.sql.*;
import java.util.*;

public interface OrderHistoryRepository {
  int writeHistory(Connection c, Object... args) throws SQLException;
}
