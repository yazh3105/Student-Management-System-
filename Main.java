package com.sms;

import com.sms.dao.CourseDAO;
import com.sms.dao.EnrollmentDAO;
import com.sms.dao.StudentDAO;
import com.sms.model.Course;
import com.sms.model.Student;
import com.sms.util.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Pattern;

/** Menu-driven command-line interface for the Student Management System. */
public class Main {

    private static final Scanner SC = new Scanner(System.in);
    private static final StudentDAO STUDENTS = new StudentDAO();
    private static final CourseDAO COURSES = new CourseDAO();
    private static final EnrollmentDAO ENROLLMENTS = new EnrollmentDAO();

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PHONE = Pattern.compile("^[0-9]{10,15}$");

    /** A database action that may throw SQLException. */
    @FunctionalInterface
    private interface SqlAction {
        void run() throws SQLException;
    }

    public static void main(String[] args) {
        try (Connection con = DBConnection.getConnection()) {
            System.out.println("Connected to database: " + con.getCatalog());
        } catch (SQLException e) {
            System.err.println("Cannot connect to MySQL: " + e.getMessage());
            System.err.println("Check db.properties (or DB_URL / DB_USER / DB_PASSWORD) and that schema.sql was run.");
            return;
        }

        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("===== STUDENT MANAGEMENT SYSTEM =====");
            System.out.println("1. Student management");
            System.out.println("2. Course management");
            System.out.println("3. Enrollment management");
            System.out.println("0. Exit");
            int choice = readInt("Choose: ");
            switch (choice) {
                case 1:
                    studentMenu();
                    break;
                case 2:
                    courseMenu();
                    break;
                case 3:
                    enrollmentMenu();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
        System.out.println("Goodbye!");
    }

    // ------------------------------------------------------------------
    // Menus
    // ------------------------------------------------------------------

    private static void studentMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Students ---");
            System.out.println("1. Add student");
            System.out.println("2. View all students");
            System.out.println("3. Search by name / department");
            System.out.println("4. Update student");
            System.out.println("5. Delete student");
            System.out.println("0. Back");
            switch (readInt("Choose: ")) {
                case 1:
                    run(Main::addStudent);
                    break;
                case 2:
                    run(Main::viewStudents);
                    break;
                case 3:
                    run(Main::searchStudents);
                    break;
                case 4:
                    run(Main::updateStudent);
                    break;
                case 5:
                    run(Main::deleteStudent);
                    break;
                case 0:
                    back = true;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void courseMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Courses ---");
            System.out.println("1. Add course");
            System.out.println("2. View all courses");
            System.out.println("3. Update course (title / credits)");
            System.out.println("4. Delete course");
            System.out.println("0. Back");
            switch (readInt("Choose: ")) {
                case 1:
                    run(Main::addCourse);
                    break;
                case 2:
                    run(Main::viewCourses);
                    break;
                case 3:
                    run(Main::updateCourse);
                    break;
                case 4:
                    run(Main::deleteCourse);
                    break;
                case 0:
                    back = true;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void enrollmentMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Enrollments ---");
            System.out.println("1. Enroll student in course");
            System.out.println("2. Drop enrollment");
            System.out.println("3. Courses of a student");
            System.out.println("4. Students in a course");
            System.out.println("5. View all enrollments");
            System.out.println("0. Back");
            switch (readInt("Choose: ")) {
                case 1:
                    run(Main::enroll);
                    break;
                case 2:
                    run(Main::drop);
                    break;
                case 3:
                    run(Main::coursesOfStudent);
                    break;
                case 4:
                    run(Main::studentsInCourse);
                    break;
                case 5:
                    run(Main::allEnrollments);
                    break;
                case 0:
                    back = true;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    // ------------------------------------------------------------------
    // Student actions
    // ------------------------------------------------------------------

    private static void addStudent() throws SQLException {
        String name = readRequired("Name: ");
        String email = readEmail("Email: ");
        String phone = readPhone("Phone (10-15 digits, blank to skip): ");
        String dept = readRequired("Department: ");
        int id = STUDENTS.add(new Student(name, email, phone, dept));
        System.out.println("Student added with ID " + id);
    }

    private static void viewStudents() throws SQLException {
        printStudents(STUDENTS.getAll());
    }

    private static void searchStudents() throws SQLException {
        String keyword = readRequired("Keyword: ");
        printStudents(STUDENTS.search(keyword));
    }

    private static void updateStudent() throws SQLException {
        int id = readInt("Student ID to update: ");
        Student s = STUDENTS.getById(id);
        if (s == null) {
            System.out.println("No student with ID " + id);
            return;
        }
        System.out.println("Leave a field blank to keep the current value.");
        String name = readOptional("Name [" + s.getName() + "]: ");
        if (!name.isEmpty()) {
            s.setName(name);
        }
        String email = readOptional("Email [" + s.getEmail() + "]: ");
        if (!email.isEmpty()) {
            if (!EMAIL.matcher(email).matches()) {
                System.out.println("Invalid email. Update cancelled.");
                return;
            }
            s.setEmail(email);
        }
        String phone = readOptional("Phone [" + (s.getPhone() == null ? "-" : s.getPhone()) + "]: ");
        if (!phone.isEmpty()) {
            if (!PHONE.matcher(phone).matches()) {
                System.out.println("Invalid phone. Update cancelled.");
                return;
            }
            s.setPhone(phone);
        }
        String dept = readOptional("Department [" + s.getDepartment() + "]: ");
        if (!dept.isEmpty()) {
            s.setDepartment(dept);
        }
        System.out.println(STUDENTS.update(s) ? "Student updated." : "Nothing was updated.");
    }

    private static void deleteStudent() throws SQLException {
        int id = readInt("Student ID to delete: ");
        Student s = STUDENTS.getById(id);
        if (s == null) {
            System.out.println("No student with ID " + id);
            return;
        }
        if (confirm("Delete " + s.getName() + " and all their enrollments?")) {
            System.out.println(STUDENTS.delete(id) ? "Student deleted." : "Nothing was deleted.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    // ------------------------------------------------------------------
    // Course actions
    // ------------------------------------------------------------------

    private static void addCourse() throws SQLException {
        String code = readRequired("Course code (e.g. CS101): ").toUpperCase();
        String title = readRequired("Title: ");
        int credits = readIntInRange("Credits (1-6): ", 1, 6);
        int seats = readIntInRange("Total seats (0-1000): ", 0, 1000);
        int id = COURSES.add(new Course(code, title, credits, seats));
        System.out.println("Course added with ID " + id);
    }

    private static void viewCourses() throws SQLException {
        List<Course> list = COURSES.getAll();
        if (list.isEmpty()) {
            System.out.println("No courses found.");
            return;
        }
        System.out.println(Course.header());
        for (Course c : list) {
            System.out.println(c);
        }
    }

    private static void updateCourse() throws SQLException {
        int id = readInt("Course ID to update: ");
        Course c = COURSES.getById(id);
        if (c == null) {
            System.out.println("No course with ID " + id);
            return;
        }
        System.out.println("Leave a field blank to keep the current value.");
        String title = readOptional("Title [" + c.getTitle() + "]: ");
        if (!title.isEmpty()) {
            c.setTitle(title);
        }
        String credits = readOptional("Credits (1-6) [" + c.getCredits() + "]: ");
        if (!credits.isEmpty()) {
            try {
                int value = Integer.parseInt(credits);
                if (value < 1 || value > 6) {
                    System.out.println("Credits must be 1-6. Update cancelled.");
                    return;
                }
                c.setCredits(value);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Update cancelled.");
                return;
            }
        }
        System.out.println(COURSES.update(c) ? "Course updated." : "Nothing was updated.");
    }

    private static void deleteCourse() throws SQLException {
        int id = readInt("Course ID to delete: ");
        Course c = COURSES.getById(id);
        if (c == null) {
            System.out.println("No course with ID " + id);
            return;
        }
        if (confirm("Delete " + c.getCourseCode() + " and all its enrollments?")) {
            System.out.println(COURSES.delete(id) ? "Course deleted." : "Nothing was deleted.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    // ------------------------------------------------------------------
    // Enrollment actions
    // ------------------------------------------------------------------

    private static void enroll() throws SQLException {
        int studentId = readInt("Student ID: ");
        int courseId = readInt("Course ID: ");
        ENROLLMENTS.enroll(studentId, courseId);
        System.out.println("Enrollment successful (transaction committed).");
    }

    private static void drop() throws SQLException {
        int studentId = readInt("Student ID: ");
        int courseId = readInt("Course ID: ");
        ENROLLMENTS.drop(studentId, courseId);
        System.out.println("Enrollment dropped and seat restored (transaction committed).");
    }

    private static void coursesOfStudent() throws SQLException {
        int studentId = readInt("Student ID: ");
        printLines(ENROLLMENTS.listByStudent(studentId),
                String.format("%-5s %-10s %-28s %s", "ID", "Code", "Title", "Enrolled on"));
    }

    private static void studentsInCourse() throws SQLException {
        int courseId = readInt("Course ID: ");
        printLines(ENROLLMENTS.listByCourse(courseId),
                String.format("%-5s %-22s %-24s %s", "ID", "Name", "Department", "Enrolled on"));
    }

    private static void allEnrollments() throws SQLException {
        printLines(ENROLLMENTS.listAll(),
                String.format("%-5s %-22s %-10s %-28s %s", "ID", "Student", "Code", "Title", "Enrolled on"));
    }

    // ------------------------------------------------------------------
    // Error handling wrapper
    // ------------------------------------------------------------------

    private static void run(SqlAction action) {
        try {
            action.run();
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Rejected by database: " + friendlyConstraintMessage(e));
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Not allowed: " + e.getMessage());
        }
    }

    private static String friendlyConstraintMessage(SQLIntegrityConstraintViolationException e) {
        String msg = e.getMessage() == null ? "" : e.getMessage();
        if (msg.contains("Duplicate entry")) {
            return "that value already exists (email or course code must be unique).";
        }
        return msg;
    }

    // ------------------------------------------------------------------
    // Printing helpers
    // ------------------------------------------------------------------

    private static void printStudents(List<Student> list) {
        if (list.isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        System.out.println(Student.header());
        for (Student s : list) {
            System.out.println(s);
        }
    }

    private static void printLines(List<String> lines, String header) {
        if (lines.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        System.out.println(header);
        for (String line : lines) {
            System.out.println(line);
        }
    }

    // ------------------------------------------------------------------
    // Input helpers
    // ------------------------------------------------------------------

    private static String readOptional(String prompt) {
        System.out.print(prompt);
        return SC.nextLine().trim();
    }

    private static String readRequired(String prompt) {
        while (true) {
            String value = readOptional(prompt);
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("This field is required.");
        }
    }

    private static String readEmail(String prompt) {
        while (true) {
            String value = readRequired(prompt);
            if (EMAIL.matcher(value).matches()) {
                return value;
            }
            System.out.println("Invalid email format.");
        }
    }

    private static String readPhone(String prompt) {
        while (true) {
            String value = readOptional(prompt);
            if (value.isEmpty() || PHONE.matcher(value).matches()) {
                return value;
            }
            System.out.println("Phone must be 10-15 digits.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            String value = readOptional(prompt);
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static int readIntInRange(String prompt, int min, int max) {
        while (true) {
            int value = readInt(prompt);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("Enter a number between " + min + " and " + max + ".");
        }
    }

    private static boolean confirm(String question) {
        while (true) {
            String answer = readOptional(question + " (y/n): ").toLowerCase();
            if (answer.equals("y") || answer.equals("yes")) {
                return true;
            }
            if (answer.equals("n") || answer.equals("no")) {
                return false;
            }
            System.out.println("Please answer y or n.");
        }
    }
}
