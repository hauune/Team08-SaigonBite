package vn.edu.tdtu.saigonbite.persistence.repository;

import java.sql.*;
import java.util.*;

public interface RefundAttemptRepository {
  int writeRefund(Connection c, Object... args) throws SQLException;
}
