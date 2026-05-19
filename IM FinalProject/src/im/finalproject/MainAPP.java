package im.finalproject;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.table.JTableHeader;

public class MainAPP {

    private static Connection conn;

    public static void main(String[] args) {
        try {
            String dbURL = "jdbc:ucanaccess://C:\\Users\\Daisy\\Documents\\COLLEGE LIFE\\College 2nd Year and 2nd sem\\Information Management\\Student Record System (Final).accdb";
            conn = DriverManager.getConnection(dbURL);
            SwingUtilities.invokeLater(MainAPP::showMainMenu);
        } catch (SQLException e) {
            showError("Database Connection Error", e.getMessage());
        }
    }

    private static void showMainMenu() {
        JFrame frame = new JFrame("Student Record System - Main Menu");
        frame.setSize(400, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setResizable(true);
        frame.setMinimumSize(new Dimension(400, 300));

        BackgroundPanel backgroundPanel = new BackgroundPanel("C:\\Users\\User\\OneDrive\\Documents\\NetBeansProjects\\IM FinalProject\\src\\im\\finalproject\\gui pic.jpg");
        backgroundPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);

        JButton studentBtn = new JButton("Student Operations");
        JButton courseBtn = new JButton("Course Operations");
        JButton enrollBtn = new JButton("Enrollment Operations");
        JButton gradeBtn = new JButton("Grade Entry Operations");
        JButton viewGradesBtn = new JButton("View Student Grades");
        JButton exitBtn = new JButton("Exit");

        JButton[] buttons = {studentBtn, courseBtn, enrollBtn, gradeBtn, viewGradesBtn, exitBtn};
        for (int i = 0; i < buttons.length; i++) {
            gbc.gridy = i;
            backgroundPanel.add(buttons[i], gbc);
        }

        studentBtn.addActionListener(e -> showStudentForm());
        courseBtn.addActionListener(e -> showCourseForm());
        enrollBtn.addActionListener(e -> showEnrollmentForm());
        gradeBtn.addActionListener(e -> showGradeForm());
        viewGradesBtn.addActionListener(e -> showGradesView());
        exitBtn.addActionListener(e -> System.exit(0));

        frame.setContentPane(backgroundPanel);
        frame.setVisible(true);
    }

    private static void showStudentForm() {
        JFrame frame = new JFrame("Student Operations");
        frame.setSize(700, 500);
        frame.setLayout(new BorderLayout());

        BackgroundPanel backgroundPanel = new BackgroundPanel("C:\\Users\\User\\OneDrive\\Documents\\NetBeansProjects\\IM FinalProject\\src\\im\\finalproject\\gui pic.jpg");
        frame.setContentPane(backgroundPanel);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        JPanel inputPanel = new JPanel(new GridLayout(3, 2));
        inputPanel.setOpaque(false); // Transparent input panel

        JTextField idField = createStyledTextField();
        JTextField nameField = createStyledTextField();
        JTextField contactField = createStyledTextField();

        inputPanel.add(createStyledLabel("Student ID (for update/delete):"));
        inputPanel.add(idField);
        inputPanel.add(createStyledLabel("Name:"));
        inputPanel.add(nameField);
        inputPanel.add(createStyledLabel("Contact:"));
        inputPanel.add(contactField);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false); // Transparent button panel
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton listBtn = new JButton("List");
        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(listBtn);
        JButton exitBtn = new JButton("Exit");
        exitBtn.addActionListener(e -> frame.dispose()); // Close the window
        buttonPanel.add(exitBtn);

        JTable table = new JTable();
        table.setOpaque(false);
        table.setForeground(Color.WHITE);
        table.setBackground(new Color(0, 0, 0, 0));
        table.setShowGrid(false);
        table.setFont(new Font("Arial", Font.BOLD, 14));

        // Transparent header
        JTableHeader header = table.getTableHeader();
        header.setOpaque(false);
        header.setForeground(Color.BLACK);
        header.setBackground(new Color(0, 0, 0, 0)); // Fully transparent
        header.setFont(new Font("Arial", Font.BOLD, 16));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        addBtn.addActionListener(e -> {
            try {
                String name = nameField.getText();
                String contact = contactField.getText();
                if (name.isEmpty() || contact.isEmpty()) {
                    showError("Validation Error", "Name and Contact are required.");
                    return;
                }
                StudentOperations.insertStudent(conn, name, contact);
                JOptionPane.showMessageDialog(frame, "Student added.");
            } catch (Exception ex) {
                showError("Insert Error", ex.getMessage());
            }
        });

        updateBtn.addActionListener(e -> {
            try {
                String idText = idField.getText();
                if (idText.isEmpty()) {
                    showError("Validation Error", "Valid Student ID is required for update.");
                    return;
                }
                String name = nameField.getText();
                String contact = contactField.getText();
                if (name.isEmpty() || contact.isEmpty()) {
                    showError("Validation Error", "Name and Contact are required for update.");
                    return;
                }

                StudentOperations.updateStudentContact(conn, Integer.parseInt(idText), name, contact);
                JOptionPane.showMessageDialog(frame, "Student updated.");

                // 🔄 Automatically refresh the table after update
                ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM student");
                table.setModel(buildTableModel(rs));

            } catch (Exception ex) {
                showError("Update Error", ex.getMessage());
            }
        });

        deleteBtn.addActionListener(e -> {
            try {
                String idText = idField.getText();
                if (idText.isEmpty()) {
                    showError("Validation Error", "Valid Student ID is required for delete.");
                    return;
                }
                StudentOperations.deleteStudent(conn, Integer.parseInt(idText));
                JOptionPane.showMessageDialog(frame, "Student deleted.");
            } catch (Exception ex) {
                showError("Delete Error", ex.getMessage());
            }
        });

        listBtn.addActionListener(e -> {
            try {
                ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM student");
                table.setModel(buildTableModel(rs));
            } catch (Exception ex) {
                showError("List Error", ex.getMessage());
            }
        });

        frame.add(inputPanel, BorderLayout.NORTH);
        frame.add(buttonPanel, BorderLayout.CENTER);
        frame.add(scrollPane, BorderLayout.SOUTH);
    }

    private static JTextField createStyledTextField() {
        JTextField textField = new JTextField();
        textField.setOpaque(false);
        textField.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1));
        textField.setForeground(Color.WHITE);
        return textField;
    }

    private static JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        return label;
    }

    private static void showError(String title, String message) {
        JOptionPane.showMessageDialog(null, message, title, JOptionPane.ERROR_MESSAGE);
    }

    private static DefaultTableModel buildTableModel(ResultSet rs) throws SQLException {
        DefaultTableModel model = new DefaultTableModel();
        ResultSetMetaData metaData = rs.getMetaData();
        int columnCount = metaData.getColumnCount();

        for (int i = 1; i <= columnCount; i++) {
            model.addColumn(metaData.getColumnName(i));
        }

        while (rs.next()) {
            Object[] rowData = new Object[columnCount];
            for (int i = 1; i <= columnCount; i++) {
                rowData[i - 1] = rs.getObject(i);
            }
            model.addRow(rowData);
        }
        return model;
    }

    static class BackgroundPanel extends JPanel {

        private ImageIcon backgroundImage;

        public BackgroundPanel(String imagePath) {
            backgroundImage = new ImageIcon(imagePath);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.drawImage(backgroundImage.getImage(), 0, 0, getWidth(), getHeight(), this);
        }
    }

    private static void showCourseForm() {
        JFrame frame = new JFrame("Course Operations");
        frame.setSize(700, 500);
        frame.setLayout(new BorderLayout());

        BackgroundPanel backgroundPanel = new BackgroundPanel("C:\\Users\\User\\OneDrive\\Documents\\NetBeansProjects\\IM FinalProject\\src\\im\\finalproject\\gui pic.jpg");
        frame.setContentPane(backgroundPanel);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        JPanel inputPanel = new JPanel(new GridLayout(3, 2));
        inputPanel.setOpaque(false); // Make transparent

        JTextField codeField = createStyledTextField();
        JTextField nameField = createStyledTextField();
        JTextField instructorField = createStyledTextField();

        inputPanel.add(createStyledLabel("Course Code:"));
        inputPanel.add(codeField);
        inputPanel.add(createStyledLabel("Course Name:"));
        inputPanel.add(nameField);
        inputPanel.add(createStyledLabel("Instructor:"));
        inputPanel.add(instructorField);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton listBtn = new JButton("List");
        JButton exitBtn = new JButton("Exit"); // New exit button

        exitBtn.addActionListener(e -> frame.dispose());

        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(listBtn);
        buttonPanel.add(exitBtn); // Add exit button

        JTable table = new JTable();
        table.setOpaque(false);
        table.setForeground(Color.WHITE);
        table.setBackground(new Color(0, 0, 0, 0));
        table.setShowGrid(false);
        table.setFont(new Font("Arial", Font.BOLD, 14));

        // Transparent header
        JTableHeader header = table.getTableHeader();
        header.setOpaque(false);
        header.setForeground(Color.BLACK);
        header.setBackground(new Color(0, 0, 0, 0)); // Fully transparent
        header.setFont(new Font("Arial", Font.BOLD, 16));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder()); // Remove border

        addBtn.addActionListener(e -> {
            try {
                CourseOperations.insertCourse(conn, codeField.getText(), nameField.getText(), instructorField.getText());
                JOptionPane.showMessageDialog(frame, "Course added.");
            } catch (Exception ex) {
                showError("Insert Error", ex.getMessage());
            }
        });

        updateBtn.addActionListener(e -> {
            try {
                CourseOperations.updateCourseDetails(conn, codeField.getText(), nameField.getText(), instructorField.getText());

                JOptionPane.showMessageDialog(frame, "Course updated.");
            } catch (Exception ex) {
                showError("Update Error", ex.getMessage());
            }
        });

        deleteBtn.addActionListener(e -> {
            try {
                CourseOperations.deleteCourse(conn, codeField.getText());
                JOptionPane.showMessageDialog(frame, "Course deleted.");
            } catch (Exception ex) {
                showError("Delete Error", ex.getMessage());
            }
        });

        listBtn.addActionListener(e -> {
            try {
                ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM course");
                table.setModel(buildTableModel(rs));
            } catch (Exception ex) {
                showError("List Error", ex.getMessage());
            }
        });

        frame.add(inputPanel, BorderLayout.NORTH);
        frame.add(buttonPanel, BorderLayout.CENTER);
        frame.add(scrollPane, BorderLayout.SOUTH);
    }

    // Declare fields globally to maintain accessibility
    private static JTextField studentNameField;
    private static JTextField studentIdField;
    private static JTextField courseCodeField;
    private static JTextField semesterField;

    private static void showEnrollmentForm() {
    // Create Frame
    JFrame frame = new JFrame("Enrollment Operations");
    frame.setSize(700, 500);
    frame.setLayout(new BorderLayout());

    // Set Background Image
    BackgroundPanel backgroundPanel = new BackgroundPanel("C:\\Users\\User\\OneDrive\\Documents\\NetBeansProjects\\IM FinalProject\\src\\im\\finalproject\\gui pic.jpg");
    frame.setContentPane(backgroundPanel);
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);

    // Initialize Input Fields
    studentNameField = createStyledTextField();
    studentIdField = createStyledTextField();
    courseCodeField = createStyledTextField(); // Now for course name
    semesterField = createStyledTextField();

    // Input Panel
    JPanel inputPanel = new JPanel(new GridLayout(4, 2));
    inputPanel.setOpaque(false);

    inputPanel.add(createStyledLabel("Student Name:"));
    inputPanel.add(studentNameField);
    inputPanel.add(createStyledLabel("Student ID:"));
    inputPanel.add(studentIdField);
    inputPanel.add(createStyledLabel("Course Name:")); // Changed label
    inputPanel.add(courseCodeField);
    inputPanel.add(createStyledLabel("Semester:"));
    inputPanel.add(semesterField);

    // Button Panel
    JPanel buttonPanel = new JPanel();
    buttonPanel.setOpaque(false);

    JButton enrollBtn = new JButton("Enroll Student");
    JButton updateBtn = new JButton("Update Enrollment");
    JButton deleteBtn = new JButton("Delete Enrollment");
    JButton listBtn = new JButton("List Enrollments");
    JButton exitBtn = new JButton("Exit");

    buttonPanel.add(enrollBtn);
    buttonPanel.add(updateBtn);
    buttonPanel.add(deleteBtn);
    buttonPanel.add(listBtn);
    buttonPanel.add(exitBtn);

    exitBtn.addActionListener(e -> frame.dispose());

    // Table Setup
    JTable table = new JTable();
    table.setOpaque(false);
    table.setForeground(Color.WHITE);
    table.setBackground(new Color(0, 0, 0, 0));
    table.setShowGrid(false);
    table.setFont(new Font("Arial", Font.BOLD, 14));

    JTableHeader header = table.getTableHeader();
    header.setOpaque(false);
    header.setForeground(Color.BLACK);
    header.setBackground(new Color(0, 0, 0, 0));
    header.setFont(new Font("Arial", Font.BOLD, 16));

    JScrollPane scrollPane = new JScrollPane(table);
    scrollPane.setOpaque(false);
    scrollPane.getViewport().setOpaque(false);
    scrollPane.setBorder(BorderFactory.createEmptyBorder());

    // Button Actions
    enrollBtn.addActionListener(e -> {
        try {
            int sid = Integer.parseInt(studentIdField.getText());
            String name = studentNameField.getText();
            String courseName = courseCodeField.getText();
            String code = EnrollmentOperations.getCourseCodeByName(conn, courseName);
            int semester = Integer.parseInt(semesterField.getText());

            EnrollmentOperations.enrollStudent(conn, sid, name, code, semester);
            JOptionPane.showMessageDialog(frame, "Enrollment successful.");
        } catch (NumberFormatException ex) {
            showError("Invalid Input", "Please enter valid numbers for Student ID and Semester.");
        } catch (Exception ex) {
            showError("Enroll Error", ex.getMessage());
        }
    });

    updateBtn.addActionListener(e -> {
        try {
            int sid = Integer.parseInt(studentIdField.getText());
            String oldCourseName = courseCodeField.getText();
            String oldCode = EnrollmentOperations.getCourseCodeByName(conn, oldCourseName);

            String newCourseName = JOptionPane.showInputDialog(frame, "Enter new Course Name:");
            String newCode = EnrollmentOperations.getCourseCodeByName(conn, newCourseName);
            int semester = Integer.parseInt(semesterField.getText());

            EnrollmentOperations.updateEnrollment(conn, sid, oldCode, newCode, semester);
            JOptionPane.showMessageDialog(frame, "Enrollment updated.");
        } catch (Exception ex) {
            showError("Update Error", ex.getMessage());
        }
    });

    deleteBtn.addActionListener(e -> {
        try {
            int sid = Integer.parseInt(studentIdField.getText());
            String courseName = courseCodeField.getText();
            String code = EnrollmentOperations.getCourseCodeByName(conn, courseName);
            int semester = Integer.parseInt(semesterField.getText());

            EnrollmentOperations.deleteEnrollment(conn, sid, code, semester);
            JOptionPane.showMessageDialog(frame, "Enrollment deleted.");

            // Refresh table after deletion
            String sql = "SELECT e.EnrollmentNumber, s.studentID, s.studentName, c.courseName, e.semester FROM enrollment e "
                    + "JOIN student s ON e.studentID = s.studentID "
                    + "JOIN course c ON e.courseCode = c.courseCode";
            ResultSet rs = conn.createStatement().executeQuery(sql);
            table.setModel(buildTableModel(rs));

        } catch (Exception ex) {
            showError("Delete Error", ex.getMessage());
        }
    });

    listBtn.addActionListener(e -> {
        try {
            String sql = "SELECT e.EnrollmentNumber, s.studentID, s.studentName, c.courseName, e.semester FROM enrollment e "
                    + "JOIN student s ON e.studentID = s.studentID "
                    + "JOIN course c ON e.courseCode = c.courseCode";
            ResultSet rs = conn.createStatement().executeQuery(sql);
            table.setModel(buildTableModel(rs));
        } catch (Exception ex) {
            showError("List Error", ex.getMessage());
        }
    });

    // Add Components to Frame
    frame.add(inputPanel, BorderLayout.NORTH);
    frame.add(buttonPanel, BorderLayout.CENTER);
    frame.add(scrollPane, BorderLayout.SOUTH);
}


    private static void showGradeForm() {
        JFrame frame = new JFrame("Grade Entry");
        frame.setSize(700, 500);
        frame.setLayout(new BorderLayout());

        BackgroundPanel backgroundPanel = new BackgroundPanel("C:\\Users\\User\\OneDrive\\Documents\\NetBeansProjects\\IM FinalProject\\src\\im\\finalproject\\gui pic.jpg");
        frame.setContentPane(backgroundPanel);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        JPanel inputPanel = new JPanel(new GridLayout(4, 2));
        inputPanel.setOpaque(false);

        JTextField studentIdField = createStyledTextField();
        JTextField courseIdField = createStyledTextField(); // Renamed from courseCodeField
        JTextField firstSemField = createStyledTextField();
        JTextField secondSemField = createStyledTextField();

        inputPanel.add(createStyledLabel("Student ID:"));
        inputPanel.add(studentIdField);
        inputPanel.add(createStyledLabel("Course ID (number):")); // Updated label
        inputPanel.add(courseIdField);
        inputPanel.add(createStyledLabel("1st Sem Grade:"));
        inputPanel.add(firstSemField);
        inputPanel.add(createStyledLabel("2nd Sem Grade:"));
        inputPanel.add(secondSemField);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        JButton saveBtn = new JButton("Save Grades");
        JButton updateBtn = new JButton("Update Grade");
        JButton deleteBtn = new JButton("Delete Grade");
        JButton listBtn = new JButton("List Grades");
        JButton exitBtn = new JButton("Exit");

        exitBtn.addActionListener(e -> frame.dispose());
        buttonPanel.add(saveBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(listBtn);
        buttonPanel.add(exitBtn);

        JTable table = new JTable();
        table.setOpaque(false);
        table.setForeground(Color.WHITE);
        table.setBackground(new Color(0, 0, 0, 0));
        table.setShowGrid(false);
        table.setFont(new Font("Arial", Font.BOLD, 14));

        JTableHeader header = table.getTableHeader();
        header.setOpaque(false);
        header.setForeground(Color.BLACK);
        header.setBackground(new Color(0, 0, 0, 0));
        header.setFont(new Font("Arial", Font.BOLD, 16));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        // Save action
        saveBtn.addActionListener(e -> {
            try {
                GradeEntryOperations.insertSemesterGrades(conn,
                        Integer.parseInt(studentIdField.getText()),
                        Integer.parseInt(courseIdField.getText()), // Now using Course ID
                        Integer.parseInt(firstSemField.getText()),
                        Integer.parseInt(secondSemField.getText()));
                JOptionPane.showMessageDialog(frame, "Grades saved.");
            } catch (Exception ex) {
                showError("Grade Error", ex.getMessage());
            }
        });

        // Update action
        updateBtn.addActionListener(e -> {
            try {
                GradeEntryOperations.updateSemesterGrades(conn,
                        Integer.parseInt(studentIdField.getText()),
                        Integer.parseInt(courseIdField.getText()), // Now using Course ID
                        Integer.parseInt(firstSemField.getText()),
                        Integer.parseInt(secondSemField.getText()));
                JOptionPane.showMessageDialog(frame, "Grades updated.");
            } catch (Exception ex) {
                showError("Update Error", ex.getMessage());
            }
        });

        // Delete action
        deleteBtn.addActionListener(e -> {
            try {
                GradeEntryOperations.deleteSemesterGrades(conn,
                        Integer.parseInt(studentIdField.getText()),
                        Integer.parseInt(courseIdField.getText())); // Now using Course ID
                JOptionPane.showMessageDialog(frame, "Grades deleted.");
            } catch (Exception ex) {
                showError("Delete Error", ex.getMessage());
            }
        });

        // List action
        listBtn.addActionListener(e -> {
            try {
                String sql = """
                SELECT s.StudentID, s.StudentName, c.CourseCode, g.FirstSemGrade, g.SecondSemGrade,
                       CASE 
                           WHEN (g.FirstSemGrade + g.SecondSemGrade) / 2.0 >= 90 THEN 4.0
                           WHEN (g.FirstSemGrade + g.SecondSemGrade) / 2.0 >= 80 THEN 3.0
                           WHEN (g.FirstSemGrade + g.SecondSemGrade) / 2.0 >= 70 THEN 2.0
                           WHEN (g.FirstSemGrade + g.SecondSemGrade) / 2.0 >= 60 THEN 1.0
                           ELSE 0.0
                       END AS GPA
                FROM Grades g
                INNER JOIN student s ON g.StudentID = s.StudentID
                INNER JOIN course c ON g.CourseCode = c.CourseID
            """;
                ResultSet rs = conn.createStatement().executeQuery(sql);
                table.setModel(buildTableModel(rs));
            } catch (Exception ex) {
                showError("List Error", ex.getMessage());
            }
        });

        frame.add(inputPanel, BorderLayout.NORTH);
        frame.add(buttonPanel, BorderLayout.CENTER);
        frame.add(scrollPane, BorderLayout.SOUTH);
    }

    private static void showGradesView() {
        try {
            String sid = JOptionPane.showInputDialog("Enter Student ID:");

            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM Grades WHERE StudentID=" + sid);

            DefaultTableModel model = buildTableModel(rs);
            JTable table = new JTable(model);
            table.setOpaque(false);
            table.setForeground(Color.WHITE);
            table.setBackground(new Color(0, 0, 0, 50)); // Slight transparency
            table.setShowGrid(false);
            table.setFont(new Font("Arial", Font.BOLD, 14));

            // ✅ GPA Calculation based on MS Access grading rules
            double totalGPA = 0;
            int count = 0;

            for (int i = 0; i < model.getRowCount(); i++) {
                Object g1 = model.getValueAt(i, model.findColumn("FirstSemGrade"));
                Object g2 = model.getValueAt(i, model.findColumn("SecondSemGrade"));

                if (g1 != null && g2 != null) {
                    double average = (Integer.parseInt(g1.toString()) + Integer.parseInt(g2.toString())) / 2.0;
                    double gpa;
                    if (average >= 90) {
                        gpa = 4.0;
                    } else if (average >= 80) {
                        gpa = 3.0;
                    } else if (average >= 70) {
                        gpa = 2.0;
                    } else if (average >= 60) {
                        gpa = 1.0;
                    } else {
                        gpa = 0.0;
                    }

                    totalGPA += gpa;
                    count++;
                }
            }

            double finalGPA = count > 0 ? totalGPA / count : 0;

            // Panel and ScrollPane adjustments
            JPanel panel = new JPanel(new BorderLayout());
            panel.setOpaque(false);
            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setOpaque(false);
            scrollPane.getViewport().setOpaque(false);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());

            JLabel gpaLabel = new JLabel("Final GPA: " + String.format("%.2f", finalGPA), SwingConstants.CENTER);
            gpaLabel.setForeground(Color.WHITE);
            gpaLabel.setFont(new Font("Arial", Font.BOLD, 16));

            panel.add(scrollPane, BorderLayout.CENTER);
            panel.add(gpaLabel, BorderLayout.SOUTH);

            // Create frame with background
            JFrame frame = new JFrame("Grades and GPA");
            frame.setSize(400, 300);
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setLocationRelativeTo(null);

            BackgroundPanel backgroundPanel = new BackgroundPanel("C:\\Users\\User\\OneDrive\\Documents\\NetBeansProjects\\IM FinalProject\\src\\im\\finalproject\\gui pic.jpg");
            backgroundPanel.setLayout(new BorderLayout());
            backgroundPanel.add(panel, BorderLayout.CENTER);

            // Exit button
            JButton exitBtn = new JButton("Exit");
            exitBtn.addActionListener(e -> frame.dispose());
            exitBtn.setBackground(new Color(0, 0, 0, 50));
            exitBtn.setForeground(Color.WHITE);
            exitBtn.setFocusPainted(false);
            exitBtn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1));

            JPanel buttonPanel = new JPanel();
            buttonPanel.setOpaque(false);
            buttonPanel.add(exitBtn);

            backgroundPanel.add(buttonPanel, BorderLayout.SOUTH);

            frame.setContentPane(backgroundPanel);
            frame.setVisible(true);
        } catch (Exception ex) {
            showError("Grades View Error", ex.getMessage());
        }
    }

    public static boolean isValidText(String input) {
        return input != null && !input.trim().isEmpty();
    }

    public static boolean isValidNumber(String input) {
        try {
            int value = Integer.parseInt(input);
            return value >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
