package com.edu.servlet;

import com.edu.config.DatabaseConfig;
import com.edu.util.JsonUtil;
import jakarta.servlet.http.*;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.MapListHandler;
import java.util.List;
import java.util.Map;

public class StatisticsServlet extends HttpServlet {
  private final QueryRunner qr = new QueryRunner(DatabaseConfig.getDataSource());

  @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
    try {
      String path = req.getPathInfo();
      List<Map<String,Object>> result = null;

      if (path == null || path.equals("/")) {
        JsonUtil.writeError(resp, 400, "请指定统计类型");
        return;
      }

      switch (path) {
        case "/students-by-speciality-year":
          result = qr.query(
            "SELECT s.id AS specialityId, s.name AS specialityName, cg.year, COUNT(st.id) AS count " +
            "FROM speciality s LEFT JOIN classgroup cg ON cg.speciality_id=s.id " +
            "LEFT JOIN student st ON st.classgroup_id=cg.id " +
            "GROUP BY s.id, s.name, cg.year ORDER BY count DESC",
            new MapListHandler());
          break;
        case "/teacher-course-count":
          result = qr.query(
            "SELECT t.id AS teacherId, t.name AS teacherName, t.title, COUNT(ct.id) AS count " +
            "FROM teacher t LEFT JOIN course_task ct ON ct.teacher_id=t.id " +
            "GROUP BY t.id, t.name, t.title ORDER BY count DESC",
            new MapListHandler());
          break;
        case "/college-course-count":
          result = qr.query(
            "SELECT co.id AS collegeId, co.name AS collegeName, COUNT(DISTINCT ct.course_id) AS count " +
            "FROM college co LEFT JOIN teacher t ON t.college_id=co.id " +
            "LEFT JOIN course_task ct ON ct.teacher_id=t.id " +
            "GROUP BY co.id, co.name ORDER BY count DESC",
            new MapListHandler());
          break;
        default:
          JsonUtil.writeError(resp, 400, "未知统计类型"); return;
      }
      JsonUtil.writeSuccess(resp, result);
    } catch (Exception e) {
      try { JsonUtil.writeError(resp, 400, e.getMessage()); } catch (Exception ex) {}
    }
  }
}
