package com.sms.dao;

import com.sms.model.Student;
import com.sms.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the students table.
 * Every query uses a PreparedStatement, so user input is never concatenated
 * into SQL (this prevents SQL injection).
 */
public class StudentDAO {

    /** CREATE: inserts a student and returns the generated student_id. */
    public int add(Student s) throws SQLException {
        String sql = "INSERT INTO students (name, email, phone, department) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getEmail());
            if (s.getPhone() == null || s.getPhone().isBlank()) {
                ps.setNull(3, Types.VARCHAR);
            } else {
                ps.setString(3, s.getPhone());
            }
            ps.setString(4, s.getDepartment());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    /** READ: all students ordered by id. */
    public List<Student> getAll() throws SQLException {
        String sql = "SELECT student_id, name, email, phone, department FROM students ORDER BY student_id";
        List<Student> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** READ: one student by id, or null if not found. */
    public Student getById(int id) throws SQLException {
        String sql = "SELECT student_id, name, email, phone, department FROM students WHERE student_id = ?";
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

    /** READ: students whose name or department contains the keyword. */
    public List<Student> search(String keyword) throws SQLException {
        String sql = "SELECT student_id, name, email, phone, department FROM students "
                + "WHERE name LIKE ? OR department LIKE ? ORDER BY student_id";
        List<Student> list = new ArrayList<>();
        String pattern = "%" + keyword + "%";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /** UPDATE: returns true if a row was changed. */
    public boolean update(Student s) throws SQLException {
        String sql = "UPDATE students SET name = ?, email = ?, phone = ?, department = ? WHERE student_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getEmail());
            if (s.getPhone() == null || s.getPhone().isBlank()) {
                ps.setNull(3, Types.VARCHAR);
            } else {
                ps.setString(3, s.getPhone());
            }
            ps.setString(4, s.getDepartment());
            ps.setInt(5, s.getStudentId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * DELETE: returns true if a row was removed.
     * Enrollment rows are removed by ON DELETE CASCADE, but the freed seats are
     * not returned automatically, so seats are restored in the same transaction.
     */
    public boolean delete(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            boolean originalAutoCommit = con.getAutoCommit();
            con.setAutoCommit(false);
            try {
                String restoreSeats = "UPDATE courses SET seats_available = seats_available + 1 "
                        + "WHERE course_id IN (SELECT course_id FROM enrollments WHERE student_id = ?)";
                try (PreparedStatement ps = con.prepareStatement(restoreSeats)) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
                int removed;
                try (PreparedStatement ps = con.prepareStatement("DELETE FROM students WHERE student_id = ?")) {
                    ps.setInt(1, id);
                    removed = ps.executeUpdate();
                }
                if (removed == 0) {
                    con.rollback();
                    return false;
                }
                con.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(originalAutoCommit);
            }
        }
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("student_id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("department"));
    }
}
