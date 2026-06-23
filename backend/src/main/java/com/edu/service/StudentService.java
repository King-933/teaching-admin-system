package com.edu.service;

import com.edu.dao.StudentDao;
import com.edu.model.Student;
import java.util.List;

public class StudentService {
  private final StudentDao dao = new StudentDao();
  public List<Student> list() throws Exception { return dao.findAll(); }
  public Student get(int id) throws Exception { Student s = dao.findById(id); if (s == null) throw new RuntimeException("学生不存在"); return s; }
  public Student add(Student s) throws Exception {
    if (s.getName() == null || s.getName().trim().isEmpty()) throw new RuntimeException("学生姓名不能为空");
    if (s.getStudentNo() == null || s.getStudentNo().trim().isEmpty()) throw new RuntimeException("学号不能为空");
    if (dao.studentNoExists(s.getStudentNo().trim(), null)) throw new RuntimeException("学号已存在");
    if (s.getClassgroupId() == null) throw new RuntimeException("请选择所属班级");
    dao.insert(s); return s;
  }
  public Student update(int id, Student s) throws Exception {
    if (s.getName() == null || s.getName().trim().isEmpty()) throw new RuntimeException("学生姓名不能为空");
    if (s.getStudentNo() == null || s.getStudentNo().trim().isEmpty()) throw new RuntimeException("学号不能为空");
    if (dao.studentNoExists(s.getStudentNo().trim(), id)) throw new RuntimeException("学号已被其他学生使用");
    Student exist = dao.findById(id); if (exist == null) throw new RuntimeException("学生不存在");
    exist.setName(s.getName().trim()); exist.setStudentNo(s.getStudentNo().trim());
    exist.setGender(s.getGender()); exist.setClassgroupId(s.getClassgroupId());
    dao.update(exist); return exist;
  }
  public void delete(int id) throws Exception {
    if (dao.findById(id) == null) throw new RuntimeException("学生不存在");
    dao.delete(id); // 选修记录由前端同步删除或后端 CASCADE
  }
}
