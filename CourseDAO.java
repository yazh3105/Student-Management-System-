package com.sms.dao;

import com.sms.model.Course;
import com.sms.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Data Access Object for the courses table. */
public class CourseDAO {

    /** CREATE: a new course starts with all seats available. Returns the generated id. */
    public int add(Course c) throws SQLException {
        String sql = "INSERT INTO courses (course_code, title, credits, total_seats, seats_available) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getCourseCode());
            ps.setString(2, c.getTitle());
            ps.setInt(3, c.getCredits());
            ps.setInt(4, c.getTotalSeats());
            ps.setInt(5, c.getTotalSeats());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    /** READ: all courses ordered by id. */
    public List<Course> getAll() throws SQLException {
        String sql = "SELECT course_id, course_code, title, credits, total_seats, seats_available "
                + "FROM courses ORDER BY course_id";
        List<Course> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** READ: one course by id, or null if not found. */
    public Course getById(int id) throws SQLException {
        String sql = "SELECT course_id, course_code, title, credits, total_seats, seats_available "
                + "FROM courses WHERE course_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    /** UPDATE: title and credits only (seat counts are managed by enrollment transactions). */
    public boolean update(Course c) throws SQLException {
        String sql = "UPDATE courses SET title = ?, credits = ? WHERE course_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getTitle());
            ps.setInt(2, c.getCredits());
            ps.setInt(3, c.getCourseId());
            return ps.executeUpdate() > 0;
        }
    }

    /** DELETE: enrollments for this course are removed by ON DELETE CASCADE. */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM courses WHERE course_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Course mapRow(ResultSet rs) throws SQLException {
        return new Course(
                rs.getInt("course_id"),
                rs.getString("course_code"),
                rs.getString("title"),
                rs.getInt("credits"),
                rs.getInt("total_seats"),
                rs.getInt("seats_available"));
    }
}
