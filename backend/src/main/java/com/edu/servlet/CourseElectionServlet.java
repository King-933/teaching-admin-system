package com.edu.servlet;

import com.edu.model.CourseElection;
import com.edu.service.CourseElectionService;
import com.edu.util.JsonUtil;
import jakarta.servlet.http.*;

public class CourseElectionServlet extends HttpServlet {
  private final CourseElectionService service = new CourseElectionService();
  @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
    try {
      String sid = req.getParameter("studentId");
      Integer studentId = (sid != null && !sid.isEmpty()) ? Integer.parseInt(sid) : null;
      JsonUtil.writeSuccess(resp, service.list(studentId));
    } catch (Exception e) { err(resp, e); }
  }
  @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) {
    try { JsonUtil.writeSuccess(resp, service.add(JsonUtil.parse(JsonUtil.readBody(req), CourseElection.class))); } catch (Exception e) { err(resp, e); }
  }
  @Override protected void doDelete(HttpServletRequest req, HttpServletResponse resp) {
    try { String p = req.getPathInfo(); if (p == null) { JsonUtil.writeError(resp, 400, "缺少ID"); return; } service.delete(Integer.parseInt(p.substring(1))); JsonUtil.writeSuccess(resp, "删除成功"); } catch (Exception e) { err(resp, e); }
  }
  private void err(HttpServletResponse resp, Exception e) { try { JsonUtil.writeError(resp, 400, e.getMessage()); } catch (Exception ex) {} }
}
