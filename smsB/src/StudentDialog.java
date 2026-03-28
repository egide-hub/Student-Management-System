import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class StudentDialog extends JDialog {
    private JTextField nameField, rollField, emailField, courseField, semesterField, phoneField;
    private JButton saveButton, cancelButton;
    private boolean saved = false;
    private Student student;

    public StudentDialog(JFrame parent, String title, Student student) {
        super(parent, title, true);
        this.student = student;

        setSize(450, 400);
        setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Create fields
        nameField = new JTextField(20);
        rollField = new JTextField(20);
        emailField = new JTextField(20);
        courseField = new JTextField(20);
        semesterField = new JTextField(20);
        phoneField = new JTextField(20);

        // If editing, populate fields
        if (student != null) {
            nameField.setText(student.getName());
            rollField.setText(student.getRollNumber());
            emailField.setText(student.getEmail());
            courseField.setText(student.getCourse());
            semesterField.setText(String.valueOf(student.getSemester()));
            phoneField.setText(student.getPhone());
        }

        // Add labels and fields - FIXED: Changed "RollNumber:" to "Roll Number:"
        String[] labels = { "Name:", "Roll Number:", "Email:", "Course:", "Semester:", "Phone:" };
        JTextField[] fields = { nameField, rollField, emailField, courseField, semesterField, phoneField };

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.anchor = GridBagConstraints.EAST;
            panel.add(new JLabel(labels[i]), gbc);

            gbc.gridx = 1;
            gbc.anchor = GridBagConstraints.WEST;
            panel.add(fields[i], gbc);
        }

        // Buttons
        JPanel buttonPanel = new JPanel();
        saveButton = new JButton("Save");
        cancelButton = new JButton("Cancel");

        saveButton.addActionListener(e -> saveStudent());
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0;
        gbc.gridy = labels.length;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(buttonPanel, gbc);

        add(panel);
    }

    private void saveStudent() {
        // Validation
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name is required!");
            return;
        }
        
        String name = nameField.getText().trim();
        String rollNumber = rollField.getText().trim();
        String email = emailField.getText().trim();
        String course = courseField.getText().trim();
        int semester;
        String phone = phoneField.getText().trim();
        
        try {
            semester = Integer.parseInt(semesterField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid semester number!");
            return;
        }
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed!");
                return;
            }
            
            if (student == null) {
                // Using roll_number (with underscore) - THIS IS CORRECT
                String query = "INSERT INTO students (name, roll_number, email, course, semester, phone) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(query);
                pstmt.setString(1, name);
                pstmt.setString(2, rollNumber);
                pstmt.setString(3, email);
                pstmt.setString(4, course);
                pstmt.setInt(5, semester);
                pstmt.setString(6, phone);
                
                pstmt.executeUpdate();
                saved = true;
                JOptionPane.showMessageDialog(this, "Student added successfully!");
                dispose();
                
            } else {
                // Using roll_number (with underscore) - THIS IS CORRECT
                String query = "UPDATE students SET name=?, roll_number=?, email=?, course=?, semester=?, phone=? WHERE id=?";
                PreparedStatement pstmt = conn.prepareStatement(query);
                pstmt.setString(1, name);
                pstmt.setString(2, rollNumber);
                pstmt.setString(3, email);
                pstmt.setString(4, course);
                pstmt.setInt(5, semester);
                pstmt.setString(6, phone);
                pstmt.setInt(7, student.getId());
                
                pstmt.executeUpdate();
                saved = true;
                JOptionPane.showMessageDialog(this, "Student updated successfully!");
                dispose();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving student: " + e.getMessage());
        }
    }

    public boolean isSaved() {
        return saved;
    }
}