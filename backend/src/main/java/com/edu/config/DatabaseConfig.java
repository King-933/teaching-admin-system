package com.edu.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;
import java.io.InputStream;
import java.util.Properties;

/**
 * HikariCP 连接池配置
 * 需求: 最小空闲5 / 最大连接20 (javaweb.txt §5.1)
 * 配置: src/main/resources/db.properties（已 gitignore）
 */
public class DatabaseConfig {
  private static HikariDataSource dataSource;

  static {
    try (InputStream in = DatabaseConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
      Properties p = new Properties();
      p.load(in);

      HikariConfig config = new HikariConfig();
      config.setJdbcUrl(p.getProperty("db.url"));
      config.setUsername(p.getProperty("db.username"));
      config.setPassword(p.getProperty("db.password"));
      config.setDriverClassName("com.mysql.cj.jdbc.Driver");
      config.setMinimumIdle(5);
      config.setMaximumPoolSize(20);
      config.setConnectionTimeout(10000);
      config.setIdleTimeout(300000);
      config.setMaxLifetime(600000);
      config.setPoolName("EduSystemPool");

      dataSource = new HikariDataSource(config);
    } catch (Exception e) {
      throw new RuntimeException("数据库配置加载失败，请检查 db.properties", e);
    }
  }

  public static DataSource getDataSource() {
    return dataSource;
  }
}
