package com.edu.dao;

import com.edu.config.DatabaseConfig;
import com.edu.model.CourseSubtask;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import com.edu.util.CamelBeanProcessor;
import org.apache.commons.dbutils.BasicRowProcessor;
import org.apache.commons.dbutils.handlers.BeanHandler;
import com.edu.util.CamelBeanProcessor;
import org.apache.commons.dbutils.BasicRowProcessor;
import java.util.List;

public class CourseSubtaskDao {
  private final QueryRunner qr = new QueryRunner(DatabaseConfig.getDataSource());

  public List<CourseSubtask> findAll() throws Exception {
    return qr.query(
      "SELECT cs.*, c.name AS courseName, t.name AS teacherName, cg.name AS className " +
      "FROM course_subtask cs LEFT JOIN course_task ct ON cs.course_task_id=ct.id " +
      "LEFT JOIN course c ON ct.course_id=c.id LEFT JOIN teacher t ON ct.teacher_id=t.id " +
      "LEFT JOIN classgroup cg ON cs.classgroup_id=cg.id ORDER BY cs.id",
      new BeanListHandler<>(CourseSubtask.class, new BasicRowProcessor(new CamelBeanProcessor())));
  }

  public CourseSubtask findById(int id) throws Exception {
    return qr.query(
      "SELECT cs.*, c.name AS courseName, t.name AS teacherName, cg.name AS className " +
      "FROM course_subtask cs LEFT JOIN course_task ct ON cs.course_task_id=ct.id " +
      "LEFT JOIN course c ON ct.course_id=c.id LEFT JOIN teacher t ON ct.teacher_id=t.id " +
      "LEFT JOIN classgroup cg ON cs.classgroup_id=cg.id WHERE cs.id=?",
      new BeanHandler<>(CourseSubtask.class, new BasicRowProcessor(new CamelBeanProcessor())), id);
  }

  public int insert(CourseSubtask cs) throws Exception {
    return qr.update("INSERT INTO course_subtask(course_task_id, classgroup_id, semester, day_of_week, start_period, end_period, location) VALUES(?,?,?,?,?,?,?)",
        cs.getCourseTaskId(), cs.getClassgroupId(), cs.getSemester(), cs.getDayOfWeek(), cs.getStartPeriod(), cs.getEndPeriod(), cs.getLocation());
  }

  public int update(CourseSubtask cs) throws Exception {
    return qr.update("UPDATE course_subtask SET course_task_id=?, classgroup_id=?, semester=?, day_of_week=?, start_period=?, end_period=?, location=? WHERE id=?",
        cs.getCourseTaskId(), cs.getClassgroupId(), cs.getSemester(), cs.getDayOfWeek(), cs.getStartPeriod(), cs.getEndPeriod(), cs.getLocation(), cs.getId());
  }

  public int delete(int id) throws Exception { return qr.update("DELETE FROM course_subtask WHERE id=?", id); }

  public boolean exists(int taskId, int classgroupId) throws Exception {
    Number n = qr.query("SELECT COUNT(*) FROM course_subtask WHERE course_task_id=? AND classgroup_id=?",
        rs -> { rs.next(); return (Number) rs.getObject(1); }, taskId, classgroupId);
    return n != null && n.intValue() > 0;
  }
}
