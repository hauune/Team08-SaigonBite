package vn.edu.tdtu.saigonbite.persistence.repository;

import java.sql.*;
import java.util.*;

public interface VoucherRepository {
  Map<String, Object> findCalculate(Connection c, Object... args) throws SQLException;
}
