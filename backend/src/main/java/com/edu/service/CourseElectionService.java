package com.edu.service;

import com.edu.dao.CourseElectionDao;
import com.edu.model.CourseElection;
import java.util.List;

public class CourseElectionService {
  private final CourseElectionDao dao = new CourseElectionDao();
  public List<CourseElection> list(Integer studentId) throws Exception { return dao.findAll(studentId); }
  public CourseElection add(CourseElection ce) throws Exception {
    if (ce.getStudentId() == null || ce.getCourseTaskId() == null) throw new RuntimeException("请选择学生和课程任务");
    if (dao.exists(ce.getStudentId(), ce.getCourseTaskId())) throw new RuntimeException("该学生已选此课程任务");
    dao.insert(ce); return ce;
  }
  public void delete(int id) throws Exception { dao.delete(id); }
}
