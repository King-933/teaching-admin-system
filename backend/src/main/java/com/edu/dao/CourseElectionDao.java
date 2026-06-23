package com.edu.dao;

import com.edu.config.DatabaseConfig;
import com.edu.model.CourseElection;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import com.edu.util.CamelBeanProcessor;
import org.apache.commons.dbutils.BasicRowProcessor;
import java.util.*;

public class CourseElectionDao {
  private final QueryRunner qr = new QueryRunner(DatabaseConfig.getDataSource());

  public List<CourseElection> findAll(Integer studentId) throws Exception {
    String sql = "SELECT ce.*, s.name AS studentName, c.name AS courseName, t.name AS teacherName " +
      "FROM course_election ce LEFT JOIN student s ON ce.student_id=s.id " +
      "LEFT JOIN course_task ct ON ce.course_task_id=ct.id LEFT JOIN course c ON ct.course_id=c.id " +
      "LEFT JOIN teacher t ON ct.teacher_id=t.id";
    List<Object> params = new ArrayList<>();
    if (studentId != null) { sql += " WHERE ce.student_id=?"; params.add(studentId); }
    sql += " ORDER BY ce.id";
    List<CourseElection> list = qr.query(sql, new BeanListHandler<>(CourseElection.class, new BasicRowProcessor(new CamelBeanProcessor())), params.toArray());
    // 为每条记录填充 subtaskInfo
    for (CourseElection e : list) {
      List<CourseElection.SubtaskInfo> subs = qr.query(
        "SELECT semester, day_of_week AS dayOfWeek, start_period AS startPeriod, end_period AS endPeriod, location " +
        "FROM course_subtask WHERE course_task_id=?",
        new BeanListHandler<>(CourseElection.SubtaskInfo.class, new BasicRowProcessor(new CamelBeanProcessor())), e.getCourseTaskId());
      e.setSubtaskInfo(subs);
    }
    return list;
  }

  public int insert(CourseElection ce) throws Exception {
    return qr.update("INSERT INTO course_election(student_id, course_task_id) VALUES(?,?)", ce.getStudentId(), ce.getCourseTaskId());
  }

  public int delete(int id) throws Exception { return qr.update("DELETE FROM course_election WHERE id=?", id); }

  public boolean exists(int studentId, int taskId) throws Exception {
    Number n = qr.query("SELECT COUNT(*) FROM course_election WHERE student_id=? AND course_task_id=?",
        rs -> { rs.next(); return (Number) rs.getObject(1); }, studentId, taskId);
    return n != null && n.intValue() > 0;
  }
}
