package com.edu.service;

import com.edu.dao.CourseSubtaskDao;
import com.edu.model.CourseSubtask;
import java.util.List;

public class CourseSubtaskService {
  private final CourseSubtaskDao dao = new CourseSubtaskDao();
  public List<CourseSubtask> list() throws Exception { return dao.findAll(); }
  public CourseSubtask get(int id) throws Exception { CourseSubtask cs = dao.findById(id); if (cs == null) throw new RuntimeException("子任务不存在"); return cs; }
  public CourseSubtask add(CourseSubtask cs) throws Exception {
    if (cs.getCourseTaskId() == null || cs.getClassgroupId() == null) throw new RuntimeException("请选择课程任务和班级");
    if (dao.exists(cs.getCourseTaskId(), cs.getClassgroupId())) throw new RuntimeException("该课程任务-班级组合已存在");
    dao.insert(cs); return cs;
  }
  public CourseSubtask update(int id, CourseSubtask cs) throws Exception {
    CourseSubtask exist = dao.findById(id); if (exist == null) throw new RuntimeException("子任务不存在");
    exist.setCourseTaskId(cs.getCourseTaskId()); exist.setClassgroupId(cs.getClassgroupId());
    exist.setSemester(cs.getSemester()); exist.setDayOfWeek(cs.getDayOfWeek());
    exist.setStartPeriod(cs.getStartPeriod()); exist.setEndPeriod(cs.getEndPeriod());
    exist.setLocation(cs.getLocation()); dao.update(exist); return exist;
  }
  public void delete(int id) throws Exception { if (dao.findById(id) == null) throw new RuntimeException("子任务不存在"); dao.delete(id); }
}
