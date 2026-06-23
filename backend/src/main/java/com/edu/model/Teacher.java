package com.edu.model;

public class Teacher {
  private Integer id;
  private String name;
  private String title;
  private Integer collegeId;
  private String collegeName; // 多表联合查询

  public Teacher() {}
  public Integer getId() { return id; }
  public void setId(Integer id) { this.id = id; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public Integer getCollegeId() { return collegeId; }
  public void setCollegeId(Integer collegeId) { this.collegeId = collegeId; }
  public String getCollegeName() { return collegeName; }
  public void setCollegeName(String collegeName) { this.collegeName = collegeName; }
}
