package com.edu.service;

import com.edu.dao.CourseTaskDao;
import com.edu.model.CourseTask;
import java.util.List;

public class CourseTaskService {
  private final CourseTaskDao dao = new CourseTaskDao();
  public List<CourseTask> list() throws Exception { return dao.findAll(); }
  public CourseTask add(CourseTask ct) throws Exception {
    if (ct.getCourseId() == null || ct.getTeacherId() == null) throw new RuntimeException("请选择课程和教师");
    if (dao.exists(ct.getCourseId(), ct.getTeacherId())) throw new RuntimeException("该课程-教师组合已存在");
    dao.insert(ct); return ct;
  }
  public void delete(int id) throws Exception {
    if (dao.hasSubtasks(id)) throw new RuntimeException("存在关联课程子任务，无法删除");
    if (dao.hasElections(id)) throw new RuntimeException("存在关联选课记录，无法删除");
    dao.delete(id);
  }
}
