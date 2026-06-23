package com.edu.service;

import com.edu.dao.CourseDao;
import com.edu.model.Course;
import java.util.List;

public class CourseService {
  private final CourseDao dao = new CourseDao();
  public List<Course> list() throws Exception { return dao.findAll(); }
  public Course get(int id) throws Exception { Course c = dao.findById(id); if (c == null) throw new RuntimeException("课程不存在"); return c; }
  public Course add(Course c) throws Exception {
    if (c.getName() == null || c.getName().trim().isEmpty()) throw new RuntimeException("课程名称不能为空");
    if (dao.nameExists(c.getName().trim(), null)) throw new RuntimeException("课程名称已存在");
    dao.insert(c); return c;
  }
  public Course update(int id, Course c) throws Exception {
    if (c.getName() == null || c.getName().trim().isEmpty()) throw new RuntimeException("课程名称不能为空");
    if (dao.nameExists(c.getName().trim(), id)) throw new RuntimeException("课程名称已存在");
    Course exist = dao.findById(id); if (exist == null) throw new RuntimeException("课程不存在");
    exist.setName(c.getName().trim()); exist.setCredit(c.getCredit()); exist.setType(c.getType());
    dao.update(exist); return exist;
  }
  public void delete(int id) throws Exception {
    if (dao.findById(id) == null) throw new RuntimeException("课程不存在");
    if (dao.hasTasks(id)) throw new RuntimeException("该课程已被课程任务引用，无法删除");
    dao.delete(id);
  }
}
