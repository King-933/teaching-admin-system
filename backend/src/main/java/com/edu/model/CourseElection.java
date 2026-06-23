package com.edu.model;

import java.util.List;

public class CourseElection {
  private Integer id;
  private Integer studentId;
  private Integer courseTaskId;
  private String studentName;
  private String courseName;
  private String teacherName;
  private List<SubtaskInfo> subtaskInfo;

  public CourseElection() {}
  public Integer getId() { return id; }
  public void setId(Integer id) { this.id = id; }
  public Integer getStudentId() { return studentId; }
  public void setStudentId(Integer studentId) { this.studentId = studentId; }
  public Integer getCourseTaskId() { return courseTaskId; }
  public void setCourseTaskId(Integer courseTaskId) { this.courseTaskId = courseTaskId; }
  public String getStudentName() { return studentName; }
  public void setStudentName(String studentName) { this.studentName = studentName; }
  public String getCourseName() { return courseName; }
  public void setCourseName(String courseName) { this.courseName = courseName; }
  public String getTeacherName() { return teacherName; }
  public void setTeacherName(String teacherName) { this.teacherName = teacherName; }
  public List<SubtaskInfo> getSubtaskInfo() { return subtaskInfo; }
  public void setSubtaskInfo(List<SubtaskInfo> subtaskInfo) { this.subtaskInfo = subtaskInfo; }

  public static class SubtaskInfo {
    private String semester;
    private Integer dayOfWeek;
    private Integer startPeriod;
    private Integer endPeriod;
    private String location;
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
    public Integer getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(Integer dayOfWeek) { this.dayOfWeek = dayOfWeek; }
    public Integer getStartPeriod() { return startPeriod; }
    public void setStartPeriod(Integer startPeriod) { this.startPeriod = startPeriod; }
    public Integer getEndPeriod() { return endPeriod; }
    public void setEndPeriod(Integer endPeriod) { this.endPeriod = endPeriod; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
  }
}
