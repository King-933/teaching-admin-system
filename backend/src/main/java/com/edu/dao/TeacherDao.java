package com.edu.dao;

import com.edu.config.DatabaseConfig;
import com.edu.model.Teacher;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import com.edu.util.CamelBeanProcessor;
import org.apache.commons.dbutils.BasicRowProcessor;
import org.apache.commons.dbutils.handlers.BeanHandler;
import com.edu.util.CamelBeanProcessor;
import org.apache.commons.dbutils.BasicRowProcessor;
import java.util.List;

public class TeacherDao {
  private final QueryRunner qr = new QueryRunner(DatabaseConfig.getDataSource());

  public List<Teacher> findAll() throws Exception {
    return qr.query("SELECT t.*, c.name AS collegeName FROM teacher t LEFT JOIN college c ON t.college_id=c.id ORDER BY t.id",
        new BeanListHandler<>(Teacher.class, new BasicRowProcessor(new CamelBeanProcessor())));
  }

  public Teacher findById(int id) throws Exception {
    return qr.query("SELECT t.*, c.name AS collegeName FROM teacher t LEFT JOIN college c ON t.college_id=c.id WHERE t.id=?",
        new BeanHandler<>(Teacher.class, new BasicRowProcessor(new CamelBeanProcessor())), id);
  }

  public int insert(Teacher t) throws Exception {
    return qr.update("INSERT INTO teacher(name, title, college_id) VALUES(?,?,?)",
        t.getName(), t.getTitle(), t.getCollegeId());
  }

  public int update(Teacher t) throws Exception {
    return qr.update("UPDATE teacher SET name=?, title=?, college_id=? WHERE id=?",
        t.getName(), t.getTitle(), t.getCollegeId(), t.getId());
  }

  public int delete(int id) throws Exception {
    return qr.update("DELETE FROM teacher WHERE id=?", id);
  }

  public boolean hasCourseTasks(int teacherId) throws Exception {
    Number n = qr.query("SELECT COUNT(*) FROM course_task WHERE teacher_id=?",
        rs -> { rs.next(); return (Number) rs.getObject(1); }, teacherId);
    return n != null && n.intValue() > 0;
  }
}
