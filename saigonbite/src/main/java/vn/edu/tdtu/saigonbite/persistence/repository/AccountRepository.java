package vn.edu.tdtu.saigonbite.persistence.repository;

import java.sql.*;
import java.util.*;

public interface AccountRepository {
  Map<String, Object> findActor(Connection c, Object... args) throws SQLException;
}
