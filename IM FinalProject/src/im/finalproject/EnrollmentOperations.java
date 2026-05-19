package im.finalproject;

import java.sql.*;

public class EnrollmentOperations {

    public static void enrollStudent(Connection conn, int studentID, String studentName, String courseCode, int semester) throws SQLException {
        String checkSql = "SELECT studentID FROM student WHERE studentID = ?";
        try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setInt(1, studentID);
            ResultSet rs = checkStmt.executeQuery();

            if (!rs.next()) {
                String insertStudentSql = "INSERT INTO student (studentID, studentName) VALUES (?, ?)";
                try (PreparedStatement insertStmt = conn.prepareStatement(insertStudentSql)) {
                    insertStmt.setInt(1, studentID);
                    insertStmt.setString(2, studentName);
                    insertStmt.executeUpdate();
                }
            }
        }

        String enrollSql = "INSERT INTO enrollment (studentID, courseCode, semester) VALUES (?, ?, ?)";
        try (PreparedStatement enrollStmt = conn.prepareStatement(enrollSql)) {
            enrollStmt.setInt(1, studentID);
            enrollStmt.setString(2, courseCode);
            enrollStmt.setInt(3, semester);
            enrollStmt.executeUpdate();
            System.out.println("Student enrolled successfully.");
        }
    }

    public static void updateEnrollment(Connection conn, int studentID, String oldCourseCode, String newCourseCode, int semester) throws SQLException {
        String sql = "UPDATE enrollment SET courseCode = ?, semester = ? WHERE studentID = ? AND courseCode = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newCourseCode);
            stmt.setInt(2, semester);
            stmt.setInt(3, studentID);
            stmt.setString(4, oldCourseCode);
            stmt.executeUpdate();
        }
    }

    public static void deleteEnrollment(Connection conn, int studentID, String courseCode, int semester) throws SQLException {
        String sql = "DELETE FROM enrollment WHERE studentID = ? AND courseCode = ? AND semester = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentID);
            stmt.setString(2, courseCode);
            stmt.setInt(3, semester);
            stmt.executeUpdate();
        }
    }

    public static String getCourseCodeByName(Connection conn, String courseName) throws SQLException {
        String sql = "SELECT courseCode FROM course WHERE courseName = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, courseName);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("courseCode");
            } else {
                throw new SQLException("Course not found.");
            }
        }
    }

    public static void listEnrollments(Connection conn) throws SQLException {
        String sql = "SELECT e.EnrollmentNumber, s.studentID, s.studentName, c.courseName, e.semester FROM enrollment e "
                   + "JOIN student s ON e.studentID = s.studentID "
                   + "JOIN course c ON e.courseCode = c.courseCode";

        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("Enrollment #: %d | ID: %d | Student: %s | Course: %s | Semester: %d\n",
                        rs.getInt("EnrollmentNumber"),
                        rs.getInt("studentID"),
                        rs.getString("studentName"),
                        rs.getString("courseName"),
                        rs.getInt("semester"));
            }
        }
    }
}
