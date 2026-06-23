package com.edu.servlet;

import com.edu.model.Teacher;
import com.edu.service.TeacherService;
import com.edu.util.JsonUtil;
import jakarta.servlet.http.*;

public class TeacherServlet extends HttpServlet {
  private final TeacherService service = new TeacherService();

  @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
    try {
      String path = req.getPathInfo();
      if (path == null || path.equals("/")) JsonUtil.writeSuccess(resp, service.list());
      else JsonUtil.writeSuccess(resp, service.get(Integer.parseInt(path.substring(1))));
    } catch (Exception e) { error(resp, e); }
  }
  @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) {
    try { JsonUtil.writeSuccess(resp, service.add(JsonUtil.parse(JsonUtil.readBody(req), Teacher.class))); } catch (Exception e) { error(resp, e); }
  }
  @Override protected void doPut(HttpServletRequest req, HttpServletResponse resp) {
    try {
      String path = req.getPathInfo(); if (path == null) { JsonUtil.writeError(resp, 400, "缺少ID"); return; }
      JsonUtil.writeSuccess(resp, service.update(Integer.parseInt(path.substring(1)), JsonUtil.parse(JsonUtil.readBody(req), Teacher.class)));
    } catch (Exception e) { error(resp, e); }
  }
  @Override protected void doDelete(HttpServletRequest req, HttpServletResponse resp) {
    try {
      String path = req.getPathInfo(); if (path == null) { JsonUtil.writeError(resp, 400, "缺少ID"); return; }
      service.delete(Integer.parseInt(path.substring(1))); JsonUtil.writeSuccess(resp, "删除成功");
    } catch (Exception e) { error(resp, e); }
  }
  private void error(HttpServletResponse resp, Exception e) {
    try { JsonUtil.writeError(resp, 400, e.getMessage()); } catch (Exception ex) {}
  }
}
