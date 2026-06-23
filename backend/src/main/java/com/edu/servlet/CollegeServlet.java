package com.edu.servlet;

import com.edu.model.College;
import com.edu.service.CollegeService;
import com.edu.util.JsonUtil;
import jakarta.servlet.http.*;

public class CollegeServlet extends HttpServlet {
  private final CollegeService service = new CollegeService();

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
    try {
      String path = req.getPathInfo(); // /{id} 或 null
      if (path == null || path.equals("/")) {
        JsonUtil.writeSuccess(resp, service.list());
      } else {
        int id = Integer.parseInt(path.substring(1));
        JsonUtil.writeSuccess(resp, service.get(id));
      }
    } catch (Exception e) {
      handleError(resp, e);
    }
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp) {
    try {
      String body = JsonUtil.readBody(req);
      College c = JsonUtil.parse(body, College.class);
      JsonUtil.writeSuccess(resp, service.add(c));
    } catch (Exception e) {
      handleError(resp, e);
    }
  }

  @Override
  protected void doPut(HttpServletRequest req, HttpServletResponse resp) {
    try {
      String path = req.getPathInfo();
      if (path == null || path.equals("/")) { JsonUtil.writeError(resp, 400, "缺少ID"); return; }
      int id = Integer.parseInt(path.substring(1));
      String body = JsonUtil.readBody(req);
      College c = JsonUtil.parse(body, College.class);
      JsonUtil.writeSuccess(resp, service.update(id, c));
    } catch (Exception e) {
      handleError(resp, e);
    }
  }

  @Override
  protected void doDelete(HttpServletRequest req, HttpServletResponse resp) {
    try {
      String path = req.getPathInfo();
      if (path == null || path.equals("/")) { JsonUtil.writeError(resp, 400, "缺少ID"); return; }
      int id = Integer.parseInt(path.substring(1));
      service.delete(id);
      JsonUtil.writeSuccess(resp, "删除成功");
    } catch (Exception e) {
      handleError(resp, e);
    }
  }

  private void handleError(HttpServletResponse resp, Exception e) {
    try {
      JsonUtil.writeError(resp, 400, e.getMessage());
    } catch (Exception ex) { ex.printStackTrace(); }
  }
}
