package com.edu.model;

public class CourseTask {
  private Integer id;
  private Integer courseId;
  private Integer teacherId;
  private String courseName;
  private String teacherName;
  private String teacherTitle;
  private String collegeName;

  public CourseTask() {}
  public Integer getId() { return id; }
  public void setId(Integer id) { this.id = id; }
  public Integer getCourseId() { return courseId; }
  public void setCourseId(Integer courseId) { this.courseId = courseId; }
  public Integer getTeacherId() { return teacherId; }
  public void setTeacherId(Integer teacherId) { this.teacherId = teacherId; }
  public String getCourseName() { return courseName; }
  public void setCourseName(String courseName) { this.courseName = courseName; }
  public String getTeacherName() { return teacherName; }
  public void setTeacherName(String teacherName) { this.teacherName = teacherName; }
  public String getTeacherTitle() { return teacherTitle; }
  public void setTeacherTitle(String teacherTitle) { this.teacherTitle = teacherTitle; }
  public String getCollegeName() { return collegeName; }
  public void setCollegeName(String collegeName) { this.collegeName = collegeName; }
}
