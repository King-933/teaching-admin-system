package com.edu.servlet;

import jakarta.servlet.*;
import java.io.IOException;

/** UTF-8 编码过滤器 */
public class EncodingFilter implements Filter {
  @Override
  public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
      throws IOException, ServletException {
    req.setCharacterEncoding("UTF-8");
    res.setCharacterEncoding("UTF-8");
    chain.doFilter(req, res);
  }
}
