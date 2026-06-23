package com.edu.model;

public class CourseSubtask {
  private Integer id;
  private Integer courseTaskId;
  private Integer classgroupId;
  private String semester;
  private Integer dayOfWeek;
  private Integer startPeriod;
  private Integer endPeriod;
  private String location;
  private String courseName;
  private String teacherName;
  private String className;

  public CourseSubtask() {}
  public Integer getId() { return id; }
  public void setId(Integer id) { this.id = id; }
  public Integer getCourseTaskId() { return courseTaskId; }
  public void setCourseTaskId(Integer courseTaskId) { this.courseTaskId = courseTaskId; }
  public Integer getClassgroupId() { return classgroupId; }
  public void setClassgroupId(Integer classgroupId) { this.classgroupId = classgroupId; }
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
  public String getCourseName() { return courseName; }
  public void setCourseName(String courseName) { this.courseName = courseName; }
  public String getTeacherName() { return teacherName; }
  public void setTeacherName(String teacherName) { this.teacherName = teacherName; }
  public String getClassName() { return className; }
  public void setClassName(String className) { this.className = className; }
}
