package com.example.model;

import java.util.List;

public class Student {
    private int id;
    private String fullName;
    private String email;
    private List<Integer> registeredCourseIds;

    public Student() {}

    public Student(int id, String fullName, String email, List<Integer> registeredCourseIds) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.registeredCourseIds = registeredCourseIds;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<Integer> getRegisteredCourseIds() {
        return registeredCourseIds;
    }

    public void setRegisteredCourseIds(List<Integer> registeredCourseIds) {
        this.registeredCourseIds = registeredCourseIds;
    }
}