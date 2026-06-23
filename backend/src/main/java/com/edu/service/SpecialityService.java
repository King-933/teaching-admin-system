package com.edu.service;

import com.edu.dao.SpecialityDao;
import com.edu.model.Speciality;
import java.util.List;

public class SpecialityService {
  private final SpecialityDao dao = new SpecialityDao();
  public List<Speciality> list() throws Exception { return dao.findAll(); }
  public Speciality get(int id) throws Exception { Speciality s = dao.findById(id); if (s == null) throw new RuntimeException("专业不存在"); return s; }
  public Speciality add(Speciality s) throws Exception {
    if (s.getName() == null || s.getName().trim().isEmpty()) throw new RuntimeException("专业名称不能为空");
    if (s.getCollegeId() == null) throw new RuntimeException("请选择所属学院");
    dao.insert(s); return s;
  }
  public Speciality update(int id, Speciality s) throws Exception {
    if (s.getName() == null || s.getName().trim().isEmpty()) throw new RuntimeException("专业名称不能为空");
    if (s.getCollegeId() == null) throw new RuntimeException("请选择所属学院");
    Speciality exist = dao.findById(id); if (exist == null) throw new RuntimeException("专业不存在");
    exist.setName(s.getName().trim()); exist.setCollegeId(s.getCollegeId()); dao.update(exist); return exist;
  }
  public void delete(int id) throws Exception {
    if (dao.findById(id) == null) throw new RuntimeException("专业不存在");
    if (dao.hasClassgroups(id)) throw new RuntimeException("存在关联班级，无法删除");
    dao.delete(id);
  }
}
