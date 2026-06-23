package com.edu.model;

public class Course {
  private Integer id;
  private String name;
  private Double credit;
  private String type;

  public Course() {}
  public Integer getId() { return id; }
  public void setId(Integer id) { this.id = id; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public Double getCredit() { return credit; }
  public void setCredit(Double credit) { this.credit = credit; }
  public String getType() { return type; }
  public void setType(String type) { this.type = type; }
}
