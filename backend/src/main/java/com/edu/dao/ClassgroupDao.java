package com.edu.dao;

import com.edu.config.DatabaseConfig;
import com.edu.model.Classgroup;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import com.edu.util.CamelBeanProcessor;
import org.apache.commons.dbutils.BasicRowProcessor;
import org.apache.commons.dbutils.handlers.BeanHandler;
import com.edu.util.CamelBeanProcessor;
import org.apache.commons.dbutils.BasicRowProcessor;
import java.util.List;

public class ClassgroupDao {
  private final QueryRunner qr = new QueryRunner(DatabaseConfig.getDataSource());

  public List<Classgroup> findAll() throws Exception {
    return qr.query(
      "SELECT cg.*, s.name AS specialityName, co.name AS collegeName FROM classgroup cg " +
      "LEFT JOIN speciality s ON cg.speciality_id=s.id LEFT JOIN college co ON s.college_id=co.id ORDER BY cg.id",
      new BeanListHandler<>(Classgroup.class, new BasicRowProcessor(new CamelBeanProcessor())));
  }
  public Classgroup findById(int id) throws Exception {
    return qr.query(
      "SELECT cg.*, s.name AS specialityName, co.name AS collegeName FROM classgroup cg " +
      "LEFT JOIN speciality s ON cg.speciality_id=s.id LEFT JOIN college co ON s.college_id=co.id WHERE cg.id=?",
      new BeanHandler<>(Classgroup.class, new BasicRowProcessor(new CamelBeanProcessor())), id);
  }
  public int insert(Classgroup cg) throws Exception {
    return qr.update("INSERT INTO classgroup(name, year, speciality_id) VALUES(?,?,?)", cg.getName(), cg.getYear(), cg.getSpecialityId());
  }
  public int update(Classgroup cg) throws Exception {
    return qr.update("UPDATE classgroup SET name=?, year=?, speciality_id=? WHERE id=?", cg.getName(), cg.getYear(), cg.getSpecialityId(), cg.getId());
  }
  public int delete(int id) throws Exception { return qr.update("DELETE FROM classgroup WHERE id=?", id); }
  public boolean hasStudents(int cgId) throws Exception {
    Number n = qr.query("SELECT COUNT(*) FROM student WHERE classgroup_id=?", rs -> { rs.next(); return (Number) rs.getObject(1); }, cgId);
    return n != null && n.intValue() > 0;
  }
  public boolean hasSubtasks(int cgId) throws Exception {
    Number n = qr.query("SELECT COUNT(*) FROM course_subtask WHERE classgroup_id=?", rs -> { rs.next(); return (Number) rs.getObject(1); }, cgId);
    return n != null && n.intValue() > 0;
  }
}
