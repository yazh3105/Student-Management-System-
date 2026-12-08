package com.sms.model;

public class Course {

    private int courseId;
    private String courseCode;
    private String title;
    private int credits;
    private int totalSeats;
    private int seatsAvailable;

    public Course() {
    }

    public Course(int courseId, String courseCode, String title, int credits,
                  int totalSeats, int seatsAvailable) {
        this.courseId = courseId;
        this.courseCode = courseCode;
        this.title = title;
        this.credits = credits;
        this.totalSeats = totalSeats;
        this.seatsAvailable = seatsAvailable;
    }

    public Course(String courseCode, String title, int credits, int totalSeats) {
        this(0, courseCode, title, credits, totalSeats, totalSeats);
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(int totalSeats) {
        this.totalSeats = totalSeats;
    }

    public int getSeatsAvailable() {
        return seatsAvailable;
    }

    public void setSeatsAvailable(int seatsAvailable) {
        this.seatsAvailable = seatsAvailable;
    }

    public static String header() {
        return String.format("%-5s %-10s %-28s %-8s %s",
                "ID", "Code", "Title", "Credits", "Seats (free/total)");
    }

    @Override
    public String toString() {
        return String.format("%-5d %-10s %-28s %-8d %d/%d",
                courseId, courseCode, title, credits, seatsAvailable, totalSeats);
    }
}
