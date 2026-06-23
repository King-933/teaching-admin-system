package com.edu.dao;

import com.edu.config.DatabaseConfig;
import com.edu.model.Student;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import com.edu.util.CamelBeanProcessor;
import org.apache.commons.dbutils.BasicRowProcessor;
import org.apache.commons.dbutils.handlers.BeanHandler;
import com.edu.util.CamelBeanProcessor;
import org.apache.commons.dbutils.BasicRowProcessor;
import java.util.List;

public class StudentDao {
  private final QueryRunner qr = new QueryRunner(DatabaseConfig.getDataSource());

  public List<Student> findAll() throws Exception {
    return qr.query(
      "SELECT st.*, cg.name AS className, s.name AS specialityName, co.name AS collegeName FROM student st " +
      "LEFT JOIN classgroup cg ON st.classgroup_id=cg.id LEFT JOIN speciality s ON cg.speciality_id=s.id LEFT JOIN college co ON s.college_id=co.id ORDER BY st.id",
      new BeanListHandler<>(Student.class, new BasicRowProcessor(new CamelBeanProcessor())));
  }
  public Student findById(int id) throws Exception {
    return qr.query(
      "SELECT st.*, cg.name AS className, s.name AS specialityName, co.name AS collegeName FROM student st " +
      "LEFT JOIN classgroup cg ON st.classgroup_id=cg.id LEFT JOIN speciality s ON cg.speciality_id=s.id LEFT JOIN college co ON s.college_id=co.id WHERE st.id=?",
      new BeanHandler<>(Student.class, new BasicRowProcessor(new CamelBeanProcessor())), id);
  }
  public int insert(Student st) throws Exception {
    return qr.update("INSERT INTO student(name, student_no, gender, classgroup_id) VALUES(?,?,?,?)",
        st.getName(), st.getStudentNo(), st.getGender(), st.getClassgroupId());
  }
  public int update(Student st) throws Exception {
    return qr.update("UPDATE student SET name=?, student_no=?, gender=?, classgroup_id=? WHERE id=?",
        st.getName(), st.getStudentNo(), st.getGender(), st.getClassgroupId(), st.getId());
  }
  public int delete(int id) throws Exception { return qr.update("DELETE FROM student WHERE id=?", id); }
  public boolean studentNoExists(String no, Integer excludeId) throws Exception {
    String sql = excludeId == null ? "SELECT COUNT(*) FROM student WHERE student_no=?" : "SELECT COUNT(*) FROM student WHERE student_no=? AND id<>?";
    Number n = excludeId == null ? qr.query(sql, rs -> { rs.next(); return (Number) rs.getObject(1); }, no)
        : qr.query(sql, rs -> { rs.next(); return (Number) rs.getObject(1); }, no, excludeId);
    return n != null && n.intValue() > 0;
  }
}
