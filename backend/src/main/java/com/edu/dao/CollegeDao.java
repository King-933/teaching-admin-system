package com.edu.dao;

import com.edu.config.DatabaseConfig;
import com.edu.model.College;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanHandler;
import com.edu.util.CamelBeanProcessor;
import org.apache.commons.dbutils.BasicRowProcessor;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import com.edu.util.CamelBeanProcessor;
import org.apache.commons.dbutils.BasicRowProcessor;
import javax.sql.DataSource;
import java.util.List;

public class CollegeDao {
  private final QueryRunner qr = new QueryRunner(DatabaseConfig.getDataSource());

  public List<College> findAll() throws Exception {
    return qr.query("SELECT * FROM college ORDER BY id", new BeanListHandler<>(College.class, new BasicRowProcessor(new CamelBeanProcessor())));
  }

  public College findById(int id) throws Exception {
    return qr.query("SELECT * FROM college WHERE id=?", new BeanHandler<>(College.class, new BasicRowProcessor(new CamelBeanProcessor())), id);
  }

  public int insert(College c) throws Exception {
    String sql = "INSERT INTO college(name, location) VALUES(?,?)";
    return qr.update(sql, c.getName(), c.getLocation());
  }

  public int update(College c) throws Exception {
    return qr.update("UPDATE college SET name=?, location=? WHERE id=?",
        c.getName(), c.getLocation(), c.getId());
  }

  public int delete(int id) throws Exception {
    return qr.update("DELETE FROM college WHERE id=?", id);
  }

  /** 检查是否存在关联教师 */
  public boolean hasTeachers(int collegeId) throws Exception {
    Number n = qr.query("SELECT COUNT(*) FROM teacher WHERE college_id=?",
        rs -> { rs.next(); return (Number) rs.getObject(1); }, collegeId);
    return n != null && n.intValue() > 0;
  }

  /** 检查是否存在关联专业 */
  public boolean hasSpecialities(int collegeId) throws Exception {
    Number n = qr.query("SELECT COUNT(*) FROM speciality WHERE college_id=?",
        rs -> { rs.next(); return (Number) rs.getObject(1); }, collegeId);
    return n != null && n.intValue() > 0;
  }
}
