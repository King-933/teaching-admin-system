package com.edu.service;

import com.edu.dao.CollegeDao;
import com.edu.model.College;
import java.util.List;

public class CollegeService {
  private final CollegeDao dao = new CollegeDao();

  public List<College> list() throws Exception {
    return dao.findAll();
  }

  public College get(int id) throws Exception {
    College c = dao.findById(id);
    if (c == null) throw new RuntimeException("学院不存在");
    return c;
  }

  public College add(College c) throws Exception {
    if (c.getName() == null || c.getName().trim().isEmpty())
      throw new RuntimeException("学院名称不能为空");
    c.setName(c.getName().trim());
    if (c.getLocation() == null) c.setLocation("");
    dao.insert(c);
    return c;
  }

  public College update(int id, College c) throws Exception {
    if (c.getName() == null || c.getName().trim().isEmpty())
      throw new RuntimeException("学院名称不能为空");
    College exist = dao.findById(id);
    if (exist == null) throw new RuntimeException("学院不存在");
    exist.setName(c.getName().trim());
    exist.setLocation(c.getLocation() != null ? c.getLocation() : "");
    dao.update(exist);
    return exist;
  }

  public void delete(int id) throws Exception {
    if (dao.findById(id) == null) throw new RuntimeException("学院不存在");
    if (dao.hasTeachers(id)) throw new RuntimeException("存在关联教师，无法删除");
    if (dao.hasSpecialities(id)) throw new RuntimeException("存在关联专业，无法删除");
    dao.delete(id);
  }
}
