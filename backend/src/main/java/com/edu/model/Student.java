package com.edu.model;

public class Student {
  private Integer id;
  private String name;
  private String studentNo;
  private String gender;
  private Integer classgroupId;
  private String className;
  private String specialityName;
  private String collegeName;

  public Student() {}
  public Integer getId() { return id; }
  public void setId(Integer id) { this.id = id; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public String getStudentNo() { return studentNo; }
  public void setStudentNo(String studentNo) { this.studentNo = studentNo; }
  public String getGender() { return gender; }
  public void setGender(String gender) { this.gender = gender; }
  public Integer getClassgroupId() { return classgroupId; }
  public void setClassgroupId(Integer classgroupId) { this.classgroupId = classgroupId; }
  public String getClassName() { return className; }
  public void setClassName(String className) { this.className = className; }
  public String getSpecialityName() { return specialityName; }
  public void setSpecialityName(String specialityName) { this.specialityName = specialityName; }
  public String getCollegeName() { return collegeName; }
  public void setCollegeName(String collegeName) { this.collegeName = collegeName; }
}
