package com.edu.service;

import com.edu.dao.ClassgroupDao;
import com.edu.model.Classgroup;
import java.util.List;

public class ClassgroupService {
  private final ClassgroupDao dao = new ClassgroupDao();
  public List<Classgroup> list() throws Exception { return dao.findAll(); }
  public Classgroup get(int id) throws Exception { Classgroup c = dao.findById(id); if (c == null) throw new RuntimeException("班级不存在"); return c; }
  public Classgroup add(Classgroup c) throws Exception {
    if (c.getName() == null || c.getName().trim().isEmpty()) throw new RuntimeException("班级名称不能为空");
    if (c.getSpecialityId() == null) throw new RuntimeException("请选择所属专业");
    dao.insert(c); return c;
  }
  public Classgroup update(int id, Classgroup c) throws Exception {
    if (c.getName() == null || c.getName().trim().isEmpty()) throw new RuntimeException("班级名称不能为空");
    Classgroup exist = dao.findById(id); if (exist == null) throw new RuntimeException("班级不存在");
    exist.setName(c.getName().trim()); exist.setYear(c.getYear()); exist.setSpecialityId(c.getSpecialityId());
    dao.update(exist); return exist;
  }
  public void delete(int id) throws Exception {
    if (dao.findById(id) == null) throw new RuntimeException("班级不存在");
    if (dao.hasStudents(id)) throw new RuntimeException("存在关联学生，无法删除");
    if (dao.hasSubtasks(id)) throw new RuntimeException("存在关联课程子任务，无法删除");
    dao.delete(id);
  }
}
