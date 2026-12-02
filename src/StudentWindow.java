package com.studentapp.ui;

import com.studentapp.db.DatabaseConnection;
import com.studentapp.model.Student;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class StudentWindow extends JFrame {
    private final JTextField nameField;
    private final JTextField emailField;
    private final JTextField courseField;
    private final DefaultListModel<Student> listModel;
    private final JList<Student> studentList;

    public StudentWindow() {
        setTitle("IntelliJ MySQL Student Directory");
        setSize(550, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Input Form Panel
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 8, 8));
        inputPanel.setBorder(BorderFactory.createTitledBorder(" Register New Student (MySQL Connected) "));

        nameField = new JTextField();
        emailField = new JTextField();
        courseField = new JTextField();

        inputPanel.add(new JLabel("  Full Name:"));
        inputPanel.add(nameField);
        inputPanel.add(new JLabel("  Email Address:"));
        inputPanel.add(emailField);
        inputPanel.add(new JLabel("  Enrolled Course:"));
        inputPanel.add(courseField);

        // Buttons Panel
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addButton = new JButton("Save to Database");
        JButton deleteButton = new JButton("Delete Selected");
        JButton refreshButton = new JButton("Refresh Records");

        actionPanel.add(addButton);
        actionPanel.add(deleteButton);
        actionPanel.add(refreshButton);

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(inputPanel, BorderLayout.CENTER);
        topContainer.add(actionPanel, BorderLayout.SOUTH);

        // Center List View
        listModel = new DefaultListModel<>();
        studentList = new JList<>(listModel);
        studentList.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scrollPane = new JScrollPane(studentList);
        scrollPane.setBorder(BorderFactory.createTitledBorder(" Database Records (students table) "));

        // Assembly
        add(topContainer, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Listeners
        addButton.addActionListener(e -> addStudentToDatabase());
        deleteButton.addActionListener(e -> deleteSelectedStudent());
        refreshButton.addActionListener(e -> loadStudentsFromDatabase());

        // Initial Data Load
        loadStudentsFromDatabase();
    }

    private void loadStudentsFromDatabase() {
        listModel.clear();
        String query = "SELECT id, name, email, course FROM students";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String email = rs.getString("email");
                String course = rs.getString("course");

                listModel.addElement(new Student(id, name, email, course));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(),
                    "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addStudentToDatabase() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String course = courseField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || course.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields must be filled out.",
                    "Input Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String query = "INSERT INTO students (name, email, course) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setString(3, course);
            pstmt.executeUpdate();

            nameField.setText("");
            emailField.setText("");
            courseField.setText("");

            loadStudentsFromDatabase(); // Refresh UI view
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to insert record: " + ex.getMessage(),
                    "SQL Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedStudent() {
        Student selected = studentList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a student record to delete.",
                    "Selection Warning", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String query = "DELETE FROM students WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, selected.getId());
            pstmt.executeUpdate();

            loadStudentsFromDatabase(); // Refresh UI view
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to delete record: " + ex.getMessage(),
                    "SQL Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void display() {
        SwingUtilities.invokeLater(() -> setVisible(true));
    }
}

