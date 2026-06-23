package com.edu.model;

public class Classgroup {
  private Integer id;
  private String name;
  private Integer year;
  private Integer specialityId;
  private String specialityName;
  private String collegeName;

  public Classgroup() {}
  public Integer getId() { return id; }
  public void setId(Integer id) { this.id = id; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public Integer getYear() { return year; }
  public void setYear(Integer year) { this.year = year; }
  public Integer getSpecialityId() { return specialityId; }
  public void setSpecialityId(Integer specialityId) { this.specialityId = specialityId; }
  public String getSpecialityName() { return specialityName; }
  public void setSpecialityName(String specialityName) { this.specialityName = specialityName; }
  public String getCollegeName() { return collegeName; }
  public void setCollegeName(String collegeName) { this.collegeName = collegeName; }
}
