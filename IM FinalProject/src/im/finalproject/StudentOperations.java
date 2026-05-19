package im.finalproject;

import java.sql.*;

public class StudentOperations {

    //insert new student
    public static void insertStudent(Connection conn, String name, String contact) throws SQLException {
        String sql = "INSERT INTO student (studentName, studentContact) VALUES (?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            //statement
            stmt.setString(1, name);
            stmt.setString(2, contact);
            stmt.executeUpdate();
            System.out.println("Student inserted.");
        }
    }

public static void updateStudentContact(Connection conn, int studentID, String name, String contact) throws SQLException {
    String sql = "UPDATE student SET studentName = ?, studentContact = ? WHERE studentID = ?";
    try (PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setString(1, name);
        stmt.setString(2, contact);
        stmt.setInt(3, studentID);

        int rowsAffected = stmt.executeUpdate();

        if (rowsAffected > 0) {
            System.out.println("Student record updated.");
        } else {
            System.out.println("No student found with ID " + studentID);
        }
    }
}


    //display all students
    public static void listStudents(Connection conn) throws SQLException {
        String sql = "SELECT * FROM student";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("\n--- Student List ---");
            while (rs.next()) {
                int id = rs.getInt("studentID");
                String name = rs.getString("studentName");
                String contact = rs.getString("studentContact");
                System.out.printf("ID: %d | Name: %s | Contact: %s\n", id, name, contact);
            }
        }
    }

    //delete student by ID
    public static void deleteStudent(Connection conn, int studentID) throws SQLException {
        String sql = "DELETE FROM student WHERE studentID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentID);
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("\n Student deleted.\n");
            } else {
                System.out.println("\nStudent ID not found.\n");
            }
        }
    }



}
