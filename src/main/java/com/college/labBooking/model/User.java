package com.college.labBooking.model;

public class User {

    private int userId;
    private String name;
    private String username;
    private String password;
    private String department;
    private int semester;
    private String role;

    public User() {
    }

    public User(int userId, String name, String username, String password,
                String department, int semester, String role) {
        this.userId = userId;
        this.name = name;
        this.username = username;
        this.password = password;
        this.department = department;
        this.semester = semester;
        this.role = role;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}