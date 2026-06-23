package com.edu.dao;

import com.edu.config.DatabaseConfig;
import com.edu.model.Course;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import com.edu.util.CamelBeanProcessor;
import org.apache.commons.dbutils.BasicRowProcessor;
import org.apache.commons.dbutils.handlers.BeanHandler;
import com.edu.util.CamelBeanProcessor;
import org.apache.commons.dbutils.BasicRowProcessor;
import java.util.List;

public class CourseDao {
  private final QueryRunner qr = new QueryRunner(DatabaseConfig.getDataSource());
  public List<Course> findAll() throws Exception { return qr.query("SELECT * FROM course ORDER BY id", new BeanListHandler<>(Course.class, new BasicRowProcessor(new CamelBeanProcessor()))); }
  public Course findById(int id) throws Exception { return qr.query("SELECT * FROM course WHERE id=?", new BeanHandler<>(Course.class, new BasicRowProcessor(new CamelBeanProcessor())), id); }
  public int insert(Course c) throws Exception { return qr.update("INSERT INTO course(name, credit, type) VALUES(?,?,?)", c.getName(), c.getCredit(), c.getType()); }
  public int update(Course c) throws Exception { return qr.update("UPDATE course SET name=?, credit=?, type=? WHERE id=?", c.getName(), c.getCredit(), c.getType(), c.getId()); }
  public int delete(int id) throws Exception { return qr.update("DELETE FROM course WHERE id=?", id); }
  public boolean nameExists(String name, Integer excludeId) throws Exception {
    String sql = excludeId == null ? "SELECT COUNT(*) FROM course WHERE name=?" : "SELECT COUNT(*) FROM course WHERE name=? AND id<>?";
    Number n = excludeId == null ? qr.query(sql, rs -> { rs.next(); return (Number) rs.getObject(1); }, name)
        : qr.query(sql, rs -> { rs.next(); return (Number) rs.getObject(1); }, name, excludeId);
    return n != null && n.intValue() > 0;
  }
  public boolean hasTasks(int courseId) throws Exception {
    Number n = qr.query("SELECT COUNT(*) FROM course_task WHERE course_id=?", rs -> { rs.next(); return (Number) rs.getObject(1); }, courseId);
    return n != null && n.intValue() > 0;
  }
}
