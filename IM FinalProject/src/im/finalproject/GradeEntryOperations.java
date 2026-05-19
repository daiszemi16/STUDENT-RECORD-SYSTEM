package im.finalproject;
import java.sql.*;

public class GradeEntryOperations {

    // Insert semester grades
    public static void insertSemesterGrades(Connection conn, int studentID, int courseCode, int firstSem, int secondSem) throws SQLException {
        String sql = "INSERT INTO Grades (StudentID, CourseCode, FirstSemGrade, SecondSemGrade) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentID);
            stmt.setInt(2, courseCode);
            stmt.setInt(3, firstSem);
            stmt.setInt(4, secondSem);
            stmt.executeUpdate();
            System.out.println("Grades inserted successfully.");
        }
    }

    // Update grades
    public static void updateSemesterGrades(Connection conn, int studentID, int courseCode, int firstSem, int secondSem) throws SQLException {
        String sql = "UPDATE Grades SET FirstSemGrade = ?, SecondSemGrade = ? WHERE StudentID = ? AND CourseCode = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, firstSem);
            stmt.setInt(2, secondSem);
            stmt.setInt(3, studentID);
            stmt.setInt(4, courseCode);
            int rowsUpdated = stmt.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("Grades updated successfully.");
            } else {
                System.out.println("No matching record found.");
                throw new SQLException("No grade record found for StudentID " + studentID + " and CourseCode " + courseCode);
            }
        }
    }

    // Delete grades
    public static void deleteSemesterGrades(Connection conn, int studentID, int courseCode) throws SQLException {
        String sql = "DELETE FROM Grades WHERE StudentID = ? AND CourseCode = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentID);
            stmt.setInt(2, courseCode);
            int rowsDeleted = stmt.executeUpdate();
            if (rowsDeleted > 0) {
                System.out.println("Grade record deleted.");
            } else {
                System.out.println("Grade not found.");
                throw new SQLException("No grade record found for StudentID " + studentID + " and CourseCode " + courseCode);
            }
        }
    }
}

