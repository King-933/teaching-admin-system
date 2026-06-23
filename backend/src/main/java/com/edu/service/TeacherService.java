package com.edu.service;

import com.edu.dao.TeacherDao;
import com.edu.model.Teacher;
import java.util.List;

public class TeacherService {
  private final TeacherDao dao = new TeacherDao();

  public List<Teacher> list() throws Exception { return dao.findAll(); }

  public Teacher get(int id) throws Exception {
    Teacher t = dao.findById(id);
    if (t == null) throw new RuntimeException("教师不存在");
    return t;
  }

  public Teacher add(Teacher t) throws Exception {
    if (t.getName() == null || t.getName().trim().isEmpty()) throw new RuntimeException("教师姓名不能为空");
    if (t.getCollegeId() == null) throw new RuntimeException("请选择所属学院");
    t.setName(t.getName().trim());
    dao.insert(t);
    return t;
  }

  public Teacher update(int id, Teacher t) throws Exception {
    if (t.getName() == null || t.getName().trim().isEmpty()) throw new RuntimeException("教师姓名不能为空");
    if (t.getCollegeId() == null) throw new RuntimeException("请选择所属学院");
    Teacher exist = dao.findById(id);
    if (exist == null) throw new RuntimeException("教师不存在");
    exist.setName(t.getName().trim());
    exist.setTitle(t.getTitle());
    exist.setCollegeId(t.getCollegeId());
    dao.update(exist);
    return exist;
  }

  public void delete(int id) throws Exception {
    if (dao.findById(id) == null) throw new RuntimeException("教师不存在");
    if (dao.hasCourseTasks(id)) throw new RuntimeException("该教师已关联课程任务，无法删除");
    dao.delete(id);
  }
}
