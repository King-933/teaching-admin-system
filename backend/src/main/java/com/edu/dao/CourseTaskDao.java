package com.edu.dao;

import com.edu.config.DatabaseConfig;
import com.edu.model.CourseTask;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import com.edu.util.CamelBeanProcessor;
import org.apache.commons.dbutils.BasicRowProcessor;
import java.util.List;

public class CourseTaskDao {
  private final QueryRunner qr = new QueryRunner(DatabaseConfig.getDataSource());

  public List<CourseTask> findAll() throws Exception {
    return qr.query(
      "SELECT ct.*, c.name AS courseName, t.name AS teacherName, t.title AS teacherTitle, co.name AS collegeName " +
      "FROM course_task ct LEFT JOIN course c ON ct.course_id=c.id LEFT JOIN teacher t ON ct.teacher_id=t.id " +
      "LEFT JOIN college co ON t.college_id=co.id ORDER BY ct.id",
      new BeanListHandler<>(CourseTask.class, new BasicRowProcessor(new CamelBeanProcessor())));
  }

  public int insert(CourseTask ct) throws Exception {
    return qr.update("INSERT INTO course_task(course_id, teacher_id) VALUES(?,?)", ct.getCourseId(), ct.getTeacherId());
  }

  public int delete(int id) throws Exception { return qr.update("DELETE FROM course_task WHERE id=?", id); }

  public boolean exists(int courseId, int teacherId) throws Exception {
    Number n = qr.query("SELECT COUNT(*) FROM course_task WHERE course_id=? AND teacher_id=?",
        rs -> { rs.next(); return (Number) rs.getObject(1); }, courseId, teacherId);
    return n != null && n.intValue() > 0;
  }

  public boolean hasSubtasks(int taskId) throws Exception {
    Number n = qr.query("SELECT COUNT(*) FROM course_subtask WHERE course_task_id=?",
        rs -> { rs.next(); return (Number) rs.getObject(1); }, taskId);
    return n != null && n.intValue() > 0;
  }

  public boolean hasElections(int taskId) throws Exception {
    Number n = qr.query("SELECT COUNT(*) FROM course_election WHERE course_task_id=?",
        rs -> { rs.next(); return (Number) rs.getObject(1); }, taskId);
    return n != null && n.intValue() > 0;
  }
}
