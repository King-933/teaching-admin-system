package com.edu.servlet;

import com.edu.model.CourseSubtask;
import com.edu.service.CourseSubtaskService;
import com.edu.util.JsonUtil;
import jakarta.servlet.http.*;

public class CourseSubtaskServlet extends HttpServlet {
  private final CourseSubtaskService service = new CourseSubtaskService();
  @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
    try { String p = req.getPathInfo(); JsonUtil.writeSuccess(resp, p == null || p.equals("/") ? service.list() : service.get(Integer.parseInt(p.substring(1)))); } catch (Exception e) { err(resp, e); }
  }
  @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) {
    try { JsonUtil.writeSuccess(resp, service.add(JsonUtil.parse(JsonUtil.readBody(req), CourseSubtask.class))); } catch (Exception e) { err(resp, e); }
  }
  @Override protected void doPut(HttpServletRequest req, HttpServletResponse resp) {
    try { String p = req.getPathInfo(); if (p == null) { JsonUtil.writeError(resp, 400, "缺少ID"); return; } JsonUtil.writeSuccess(resp, service.update(Integer.parseInt(p.substring(1)), JsonUtil.parse(JsonUtil.readBody(req), CourseSubtask.class))); } catch (Exception e) { err(resp, e); }
  }
  @Override protected void doDelete(HttpServletRequest req, HttpServletResponse resp) {
    try { String p = req.getPathInfo(); if (p == null) { JsonUtil.writeError(resp, 400, "缺少ID"); return; } service.delete(Integer.parseInt(p.substring(1))); JsonUtil.writeSuccess(resp, "删除成功"); } catch (Exception e) { err(resp, e); }
  }
  private void err(HttpServletResponse resp, Exception e) { try { JsonUtil.writeError(resp, 400, e.getMessage()); } catch (Exception ex) {} }
}
