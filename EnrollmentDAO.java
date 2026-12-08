package com.sms.dao;

import com.sms.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Enrollment operations. enroll() and drop() each touch two tables
 * (enrollments + courses), so they run inside a transaction:
 * either BOTH changes are saved (commit) or NEITHER is (rollback).
 */
public class EnrollmentDAO {

    /**
     * Enrolls a student in a course.
     *
     * @throws IllegalArgumentException if the student or course does not exist
     * @throws IllegalStateException    if the course is full or the student is already enrolled
     * @throws SQLException             on any database error (transaction is rolled back)
     */
    public void enroll(int studentId, int courseId) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            boolean originalAutoCommit = con.getAutoCommit();
            con.setAutoCommit(false); // begin transaction
            try {
                if (!exists(con, "SELECT 1 FROM students WHERE student_id = ?", studentId)) {
                    throw new IllegalArgumentException("Student not found: " + studentId);
                }

                // Lock the course row so two users cannot take the last seat at the same time.
                int seats;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT seats_available FROM courses WHERE course_id = ? FOR UPDATE")) {
                    ps.setInt(1, courseId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Course not found: " + courseId);
                        }
                        seats = rs.getInt(1);
                    }
                }
                if (seats <= 0) {
                    throw new IllegalStateException("No seats available in this course.");
                }

                if (exists(con, "SELECT 1 FROM enrollments WHERE student_id = ? AND course_id = ?",
                        studentId, courseId)) {
                    throw new IllegalStateException("Student is already enrolled in this course.");
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO enrollments (student_id, course_id) VALUES (?, ?)")) {
                    ps.setInt(1, studentId);
                    ps.setInt(2, courseId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE courses SET seats_available = seats_available - 1 "
                                + "WHERE course_id = ? AND seats_available > 0")) {
                    ps.setInt(1, courseId);
                    if (ps.executeUpdate() != 1) {
                        throw new IllegalStateException("Could not reserve a seat. Try again.");
                    }
                }

                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(originalAutoCommit);
            }
        }
    }

    /**
     * Removes an enrollment and gives the seat back.
     *
     * @throws IllegalArgumentException if the student is not enrolled in that course
     */
    public void drop(int studentId, int courseId) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            boolean originalAutoCommit = con.getAutoCommit();
            con.setAutoCommit(false);
            try {
                int removed;
                try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM enrollments WHERE student_id = ? AND course_id = ?")) {
                    ps.setInt(1, studentId);
                    ps.setInt(2, courseId);
                    removed = ps.executeUpdate();
                }
                if (removed == 0) {
                    throw new IllegalArgumentException("No such enrollment found.");
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE courses SET seats_available = seats_available + 1 WHERE course_id = ?")) {
                    ps.setInt(1, courseId);
                    ps.executeUpdate();
                }

                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(originalAutoCommit);
            }
        }
    }

    /** Courses a given student is enrolled in (formatted lines). */
    public List<String> listByStudent(int studentId) throws SQLException {
        String sql = "SELECT c.course_id, c.course_code, c.title, e.enrolled_on "
                + "FROM enrollments e JOIN courses c ON c.course_id = e.course_id "
                + "WHERE e.student_id = ? ORDER BY e.enrolled_on";
        List<String> lines = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lines.add(String.format("%-5d %-10s %-28s %s",
                            rs.getInt("course_id"), rs.getString("course_code"),
                            rs.getString("title"), rs.getTimestamp("enrolled_on")));
                }
            }
        }
        return lines;
    }

    /** Students enrolled in a given course (formatted lines). */
    public List<String> listByCourse(int courseId) throws SQLException {
        String sql = "SELECT s.student_id, s.name, s.department, e.enrolled_on "
                + "FROM enrollments e JOIN students s ON s.student_id = e.student_id "
                + "WHERE e.course_id = ? ORDER BY s.name";
        List<String> lines = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lines.add(String.format("%-5d %-22s %-24s %s",
                            rs.getInt("student_id"), rs.getString("name"),
                            rs.getString("department"), rs.getTimestamp("enrolled_on")));
                }
            }
        }
        return lines;
    }

    /** Every enrollment with student and course names (formatted lines). */
    public List<String> listAll() throws SQLException {
        String sql = "SELECT e.enrollment_id, s.name, c.course_code, c.title, e.enrolled_on "
                + "FROM enrollments e "
                + "JOIN students s ON s.student_id = e.student_id "
                + "JOIN courses c ON c.course_id = e.course_id "
                + "ORDER BY e.enrollment_id";
        List<String> lines = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lines.add(String.format("%-5d %-22s %-10s %-28s %s",
                        rs.getInt("enrollment_id"), rs.getString("name"),
                        rs.getString("course_code"), rs.getString("title"),
                        rs.getTimestamp("enrolled_on")));
            }
        }
        return lines;
    }

    private boolean exists(Connection con, String sql, int... params) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setInt(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
