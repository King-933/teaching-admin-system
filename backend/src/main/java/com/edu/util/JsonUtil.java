package com.edu.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Jackson JSON 工具
 * 统一响应格式: { "code": 200, "data": ... } 或 { "code": 400, "message": "..." }
 */
public class JsonUtil {
  private static final ObjectMapper MAPPER = new ObjectMapper();

  /** 成功响应 */
  public static void writeSuccess(HttpServletResponse resp, Object data) throws IOException {
    resp.setContentType("application/json;charset=UTF-8");
    PrintWriter out = resp.getWriter();
    out.print("{\"code\":200,\"data\":" + MAPPER.writeValueAsString(data) + "}");
    out.flush();
  }

  /** 错误响应 */
  public static void writeError(HttpServletResponse resp, int code, String message) throws IOException {
    resp.setContentType("application/json;charset=UTF-8");
    PrintWriter out = resp.getWriter();
    out.print("{\"code\":" + code + ",\"message\":\"" + escape(message) + "\"}");
    out.flush();
  }

  /** 从 JSON 字符串反序列化 */
  public static <T> T parse(String json, Class<T> clazz) throws IOException {
    return MAPPER.readValue(json, clazz);
  }

  /** 从请求体读取字符串 */
  public static String readBody(jakarta.servlet.http.HttpServletRequest req) throws IOException {
    return new String(req.getInputStream().readAllBytes(), "UTF-8");
  }

  private static String escape(String s) {
    return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
  }
}
