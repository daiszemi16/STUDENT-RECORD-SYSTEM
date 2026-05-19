package im.finalproject;

import java.sql.*;

public class CourseOperations {

//insert a new course
    public static void insertCourse(Connection conn, String code, String name, String instructor) throws SQLException {
        String sql = "INSERT INTO course (courseCode, courseName, courseInstructor) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, code);
            stmt.setString(2, name);
            stmt.setString(3, instructor);
            stmt.executeUpdate();
            System.out.println("Course inserted.\n");
        }
    }
public static void updateCourseDetails(Connection conn, String courseCode, String newCourseName, String newInstructor) throws SQLException {
    String sql = "UPDATE course SET courseName = ?, courseInstructor = ? WHERE courseCode = ?";
    try (PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setString(1, newCourseName);
        stmt.setString(2, newInstructor);
        stmt.setString(3, courseCode);
        stmt.executeUpdate();
        System.out.println("Course name and instructor updated.\n");
    }
}


    //display all courses
    public static void listCourses(Connection conn) throws SQLException {
        String sql = "SELECT * FROM course";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("ID: %d | Code: %s | Name: %s | Instructor: %s\n",
                        //result
                        rs.getInt("courseID"),
                        rs.getString("courseCode"),
                        rs.getString("courseName"),
                        rs.getString("courseInstructor"));
            }
        }
    }

    //delete course by code
    public static void deleteCourse(Connection conn, String courseCode) throws SQLException {
        String sql = "DELETE FROM course WHERE courseCode = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            //statement
            stmt.setString(1, courseCode);
            stmt.executeUpdate();
            System.out.println("Course deleted. \n");
        }
    }
}
