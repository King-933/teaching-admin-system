package com.edu.servlet;

import com.edu.config.DatabaseConfig;
import com.edu.util.JsonUtil;
import jakarta.servlet.http.*;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.MapListHandler;
import java.util.List;
import java.util.Map;

/**
 * 课表查看
 * GET /api/schedule/classgroup/{id}
 * GET /api/schedule/student/{id}
 */
public class ScheduleServlet extends HttpServlet {
  private final QueryRunner qr = new QueryRunner(DatabaseConfig.getDataSource());

  @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
    try {
      String path = req.getPathInfo(); // /classgroup/1 或 /student/1
      if (path == null) { JsonUtil.writeError(resp, 400, "缺少参数"); return; }

      String[] parts = path.split("/");
      if (parts.length < 3) { JsonUtil.writeError(resp, 400, "参数格式错误"); return; }

      String type = parts[1];
      int id = Integer.parseInt(parts[2]);

      if ("classgroup".equals(type)) {
        List<Map<String,Object>> list = qr.query(
          "SELECT cs.semester, cs.day_of_week AS dayOfWeek, cs.start_period AS startPeriod, cs.end_period AS endPeriod, " +
          "cs.location, c.name AS courseName, t.name AS teacherName " +
          "FROM course_subtask cs LEFT JOIN course_task ct ON cs.course_task_id=ct.id " +
          "LEFT JOIN course c ON ct.course_id=c.id LEFT JOIN teacher t ON ct.teacher_id=t.id " +
          "WHERE cs.classgroup_id=? ORDER BY cs.day_of_week, cs.start_period",
          new MapListHandler(), id);
        JsonUtil.writeSuccess(resp, list);
      } else if ("student".equals(type)) {
        List<Map<String,Object>> list = qr.query(
          "SELECT cs.semester, cs.day_of_week AS dayOfWeek, cs.start_period AS startPeriod, cs.end_period AS endPeriod, " +
          "cs.location, c.name AS courseName, t.name AS teacherName " +
          "FROM course_election ce LEFT JOIN course_task ct ON ce.course_task_id=ct.id " +
          "INNER JOIN course_subtask cs ON cs.course_task_id=ct.id " +
          "LEFT JOIN course c ON ct.course_id=c.id LEFT JOIN teacher t ON ct.teacher_id=t.id " +
          "WHERE ce.student_id=? ORDER BY cs.day_of_week, cs.start_period",
          new MapListHandler(), id);
        JsonUtil.writeSuccess(resp, list);
      } else {
        JsonUtil.writeError(resp, 400, "未知课表类型");
      }
    } catch (Exception e) {
      try { JsonUtil.writeError(resp, 400, e.getMessage()); } catch (Exception ex) {}
    }
  }
}
