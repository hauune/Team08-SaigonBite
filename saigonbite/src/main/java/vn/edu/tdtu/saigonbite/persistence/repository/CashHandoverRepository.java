package vn.edu.tdtu.saigonbite.persistence.repository;

import java.sql.*;
import java.util.*;

public interface CashHandoverRepository {
  long createHandover(Connection c, Object... args) throws SQLException;
}
