package com.example.app.infrastructure.datasource;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.Properties;

public class DatabaseConfig {
  private final Properties p = new Properties();

  public DatabaseConfig() {
    String config = getClass().getResource("/db.properties") == null ? "/db.properties.example" : "/db.properties";
    try (InputStream in = getClass().getResourceAsStream(config)) {
      if (in == null) throw new IllegalStateException("Не найден db.properties");
      p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  public Connection getConnection() throws SQLException {
    return DriverManager.getConnection(
        p.getProperty("db.url"), p.getProperty("db.user"), p.getProperty("db.password"));
  }
}
