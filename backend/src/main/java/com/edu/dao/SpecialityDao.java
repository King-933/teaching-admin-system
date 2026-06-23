package com.edu.dao;

import com.edu.config.DatabaseConfig;
import com.edu.model.Speciality;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import com.edu.util.CamelBeanProcessor;
import org.apache.commons.dbutils.BasicRowProcessor;
import org.apache.commons.dbutils.handlers.BeanHandler;
import com.edu.util.CamelBeanProcessor;
import org.apache.commons.dbutils.BasicRowProcessor;
import java.util.List;

public class SpecialityDao {
  private final QueryRunner qr = new QueryRunner(DatabaseConfig.getDataSource());

  public List<Speciality> findAll() throws Exception {
    return qr.query("SELECT s.*, c.name AS collegeName FROM speciality s LEFT JOIN college c ON s.college_id=c.id ORDER BY s.id",
        new BeanListHandler<>(Speciality.class, new BasicRowProcessor(new CamelBeanProcessor())));
  }
  public Speciality findById(int id) throws Exception {
    return qr.query("SELECT s.*, c.name AS collegeName FROM speciality s LEFT JOIN college c ON s.college_id=c.id WHERE s.id=?",
        new BeanHandler<>(Speciality.class, new BasicRowProcessor(new CamelBeanProcessor())), id);
  }
  public int insert(Speciality s) throws Exception {
    return qr.update("INSERT INTO speciality(name, college_id) VALUES(?,?)", s.getName(), s.getCollegeId());
  }
  public int update(Speciality s) throws Exception {
    return qr.update("UPDATE speciality SET name=?, college_id=? WHERE id=?", s.getName(), s.getCollegeId(), s.getId());
  }
  public int delete(int id) throws Exception { return qr.update("DELETE FROM speciality WHERE id=?", id); }
  public boolean hasClassgroups(int specId) throws Exception {
    Number n = qr.query("SELECT COUNT(*) FROM classgroup WHERE speciality_id=?",
        rs -> { rs.next(); return (Number) rs.getObject(1); }, specId);
    return n != null && n.intValue() > 0;
  }
}
