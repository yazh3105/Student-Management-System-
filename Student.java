package com.sms.model;

public class Student {

    private int studentId;
    private String name;
    private String email;
    private String phone;
    private String department;

    public Student() {
    }

    public Student(int studentId, String name, String email, String phone, String department) {
        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.department = department;
    }

    public Student(String name, String email, String phone, String department) {
        this(0, name, email, phone, department);
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public static String header() {
        return String.format("%-5s %-22s %-28s %-12s %s",
                "ID", "Name", "Email", "Phone", "Department");
    }

    @Override
    public String toString() {
        return String.format("%-5d %-22s %-28s %-12s %s",
                studentId, name, email, phone == null ? "-" : phone, department);
    }
}
