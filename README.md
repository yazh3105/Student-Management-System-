# Student Management System (Java + JDBC + MySQL)

A menu-driven Java command-line application that connects to a real MySQL database using JDBC.
It manages **students**, **courses** and **enrollments** with full CRUD operations, prepared
statements, and transaction logic (commit / rollback).

## Learning objectives covered

| Objective | Where it is covered |
|-----------|---------------------|
| Database concepts, SQL fundamentals, MySQL setup | `db/schema.sql` (tables, primary/foreign keys, UNIQUE, CHECK, indexes, seed data) |
| JDBC architecture, connections, statements, prepared statements | `util/DBConnection.java`, all classes in `dao/` |
| CRUD and secure transaction logic from a Java CLI | `StudentDAO`, `CourseDAO`, `EnrollmentDAO` (`enroll` / `drop` use `setAutoCommit(false)`, `commit`, `rollback`) |
| Java + MySQL management system | `Main.java` menu linking the Java front end to the database tables |

## Database design

```
students (student_id PK, name, email UNIQUE, phone, department, created_at)
courses  (course_id PK, course_code UNIQUE, title, credits, total_seats, seats_available)
enrollments (enrollment_id PK, student_id FK, course_id FK, enrolled_on, UNIQUE(student_id, course_id))
```

`enrollments` is the link table of a many-to-many relationship between students and courses.
Foreign keys use `ON DELETE CASCADE`.

## Project structure

```
student-management-system/
├── db/schema.sql
├── db.properties.example
├── pom.xml
└── src/main/java/com/sms/
    ├── Main.java
    ├── dao/
    │   ├── StudentDAO.java
    │   ├── CourseDAO.java
    │   └── EnrollmentDAO.java
    ├── model/
    │   ├── Student.java
    │   └── Course.java
    └── util/
        └── DBConnection.java
```

## How JDBC is used

1. `DriverManager.getConnection(url, user, password)` opens a connection (`DBConnection`).
2. `PreparedStatement` with `?` placeholders runs every query, so user input is never
   concatenated into SQL (protects against SQL injection).
3. `ResultSet` rows are mapped into `Student` / `Course` objects.
4. `try-with-resources` closes connections, statements and result sets automatically.
5. **Transactions:** `EnrollmentDAO.enroll()` inserts into `enrollments` and decrements
   `courses.seats_available` as one unit. The course row is locked with `SELECT ... FOR UPDATE`
   so two users cannot take the last seat at the same time. Any failure triggers `rollback()`.

## Requirements

- JDK 17 or newer
- Maven 3.6 or newer
- MySQL 8.x running locally

## Setup and run

1. Create the database and tables:

   ```bash
   mysql -u root -p < db/schema.sql
   ```

   Note: this script **drops and recreates** the `student_mgmt` database.

2. Configure credentials (this file is git-ignored):

   ```bash
   cp db.properties.example db.properties
   # edit db.properties and set db.password
   ```

   Alternatively set the environment variables `DB_URL`, `DB_USER` and `DB_PASSWORD`.

3. Compile and run:

   ```bash
   mvn compile exec:java
   ```

## Features

- Students: add, list, search (name or department), update, delete
- Courses: add, list, update (title / credits), delete
- Enrollments: enroll, drop, courses of a student, students of a course, list all
- Input validation (email format, phone digits, credit range) and friendly error messages
- Duplicate email or course code is rejected by UNIQUE constraints and reported clearly

## Transaction demo

The seed data gives `CS301` only **2 seats**. Enroll students 1 and 2 in course 3, then try
student 3: the application refuses with "No seats available" and nothing is written.
Dropping an enrollment restores the seat.

## Push to GitHub

```bash
git init
git add .
git commit -m "Student Management System: Java + JDBC + MySQL"
git branch -M main
git remote add origin https://github.com/<your-username>/<your-repo>.git
git push -u origin main
```

`db.properties` is listed in `.gitignore`, so your real password is not pushed.
