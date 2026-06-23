package com.edu.util;

import org.apache.commons.dbutils.BeanProcessor;
import java.beans.PropertyDescriptor;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Arrays;

/**
 * 扩展 BeanProcessor — column_name → columnName 自动映射
 */
public class CamelBeanProcessor extends BeanProcessor {
  @Override
  protected int[] mapColumnsToProperties(ResultSetMetaData meta, PropertyDescriptor[] props) throws SQLException {
    int cols = meta.getColumnCount();
    int[] mapping = new int[cols + 1];
    Arrays.fill(mapping, PROPERTY_NOT_FOUND);

    for (int col = 1; col <= cols; col++) {
      String columnName = meta.getColumnLabel(col);
      if (columnName == null || columnName.isEmpty()) columnName = meta.getColumnName(col);
      String camelName = toCamel(columnName);

      for (int i = 0; i < props.length; i++) {
        if (camelName.equalsIgnoreCase(props[i].getName())) {
          mapping[col] = i;
          break;
        }
      }
    }
    return mapping;
  }

  private String toCamel(String s) {
    StringBuilder sb = new StringBuilder();
    boolean upper = false;
    for (char c : s.toCharArray()) {
      if (c == '_') { upper = true; continue; }
      sb.append(upper ? Character.toUpperCase(c) : Character.toLowerCase(c));
      upper = false;
    }
    return sb.toString();
  }
}
