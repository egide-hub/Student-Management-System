import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;

public class MainPage extends JFrame {
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JButton addButton, editButton, deleteButton, refreshButton, searchButton;
    private JLabel totalStudentsLabel;  // Add this as class variable
    
    public MainPage() {
        setTitle("Student Management System - Main Page");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Create main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(new Color(240, 240, 240));
        
        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(70, 130, 200));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel titleLabel = new JLabel("Student Management System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        JLabel userLabel = new JLabel("Welcome, Admin!");
        userLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        userLabel.setForeground(Color.WHITE);
        headerPanel.add(userLabel, BorderLayout.EAST);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Top panel for search and buttons
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.setBackground(Color.WHITE);
        
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(new Font("Arial", Font.BOLD, 12));
        
        searchField = new JTextField(20);
        searchField.setFont(new Font("Arial", Font.PLAIN, 12));
        
        searchButton = new JButton("Search");
        searchButton.setFont(new Font("Arial", Font.PLAIN, 12));
        searchButton.addActionListener(e -> searchStudents());
        
        addButton = new JButton("Add Student");
        editButton = new JButton("Edit Student");
        deleteButton = new JButton("Delete Student");
        refreshButton = new JButton("Refresh");
        
        addButton.setFont(new Font("Arial", Font.PLAIN, 12));
        editButton.setFont(new Font("Arial", Font.PLAIN, 12));
        deleteButton.setFont(new Font("Arial", Font.PLAIN, 12));
        refreshButton.setFont(new Font("Arial", Font.PLAIN, 12));
        
        addButton.setBackground(new Color(46, 204, 113));
        editButton.setBackground(new Color(241, 196, 15));
        deleteButton.setBackground(new Color(231, 76, 60));
        refreshButton.setBackground(new Color(52, 152, 219));
        
        addButton.setForeground(Color.WHITE);
        editButton.setForeground(Color.WHITE);
        deleteButton.setForeground(Color.WHITE);
        refreshButton.setForeground(Color.WHITE);
        
        addButton.addActionListener(e -> showAddStudentDialog());
        editButton.addActionListener(e -> showEditStudentDialog());
        deleteButton.addActionListener(e -> deleteStudent());
        refreshButton.addActionListener(e -> loadStudentData());
        
        topPanel.add(searchLabel);
        topPanel.add(searchField);
        topPanel.add(searchButton);
        topPanel.add(Box.createHorizontalStrut(20));
        topPanel.add(addButton);
        topPanel.add(editButton);
        topPanel.add(deleteButton);
        topPanel.add(refreshButton);
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        
        // Table setup
        String[] columns = { "ID", "Name", "Roll Number", "Email", "Course", "Semester", "Phone" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        studentTable = new JTable(tableModel);
        studentTable.setFont(new Font("Arial", Font.PLAIN, 12));
        studentTable.setRowHeight(25);
        studentTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        // Set column widths
        studentTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        studentTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        studentTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        studentTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        studentTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        studentTable.getColumnModel().getColumn(5).setPreferredWidth(70);
        studentTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        
        JScrollPane scrollPane = new JScrollPane(studentTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Bottom panel with total students - FIXED
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(240, 240, 240));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        totalStudentsLabel = new JLabel("Total Students: 0");
        totalStudentsLabel.setFont(new Font("Arial", Font.BOLD, 14));
        totalStudentsLabel.setForeground(new Color(70, 130, 200));
        bottomPanel.add(totalStudentsLabel);
        
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // Load initial data
        loadStudentData();
    }
    
    private void loadStudentData() {
        System.out.println("=== Loading Student Data ===");
        tableModel.setRowCount(0);
        String query = "SELECT id, name, roll_number, email, course, semester, phone FROM students ORDER BY id";
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                System.err.println("ERROR: Database connection is null!");
                JOptionPane.showMessageDialog(this, "Cannot connect to database!");
                return;
            }
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            int rowCount = 0;
            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(String.valueOf(rs.getInt("id")));
                row.add(rs.getString("name"));
                row.add(rs.getString("roll_number"));
                row.add(rs.getString("email"));
                row.add(rs.getString("course"));
                row.add(String.valueOf(rs.getInt("semester")));
                row.add(rs.getString("phone"));
                tableModel.addRow(row);
                rowCount++;
            }
            
            System.out.println("Loaded " + rowCount + " students");
            
            // FIXED: Update the total students label directly
            totalStudentsLabel.setText("Total Students: " + rowCount);
            
            if (rowCount == 0) {
                JOptionPane.showMessageDialog(this,
                        "No students found in database.\nClick 'Add Student' to add some.",
                        "No Data",
                        JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (SQLException e) {
            System.err.println("SQL Error: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error loading student data:\n" + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void searchStudents() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            loadStudentData();
            return;
        }
        
        tableModel.setRowCount(0);
        String query = "SELECT id, name, roll_number, email, course, semester, phone FROM students WHERE name LIKE ? OR roll_number LIKE ? OR email LIKE ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            String searchPattern = "%" + searchTerm + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            
            ResultSet rs = pstmt.executeQuery();
            
            int rowCount = 0;
            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(String.valueOf(rs.getInt("id")));
                row.add(rs.getString("name"));
                row.add(rs.getString("roll_number"));
                row.add(rs.getString("email"));
                row.add(rs.getString("course"));
                row.add(String.valueOf(rs.getInt("semester")));
                row.add(rs.getString("phone"));
                tableModel.addRow(row);
                rowCount++;
            }
            
            // FIXED: Update total for search results
            totalStudentsLabel.setText("Search Results: " + rowCount + " student(s) found");
            
            if (rowCount == 0) {
                JOptionPane.showMessageDialog(this, "No students found matching: " + searchTerm);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error searching students!");
        }
    }
    
    private void showAddStudentDialog() {
        StudentDialog dialog = new StudentDialog(this, "Add Student", null);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadStudentData();
        }
    }
    
    private void showEditStudentDialog() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student to edit!");
            return;
        }
        
        int studentId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
        Student student = getStudentById(studentId);
        
        if (student != null) {
            StudentDialog dialog = new StudentDialog(this, "Edit Student", student);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                loadStudentData();
            }
        }
    }
    
    private void deleteStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student to delete!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this student?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            int studentId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
            String query = "DELETE FROM students WHERE id = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                    PreparedStatement pstmt = conn.prepareStatement(query)) {
                
                pstmt.setInt(1, studentId);
                int rowsDeleted = pstmt.executeUpdate();
                
                if (rowsDeleted > 0) {
                    JOptionPane.showMessageDialog(this, "Student deleted successfully!");
                    loadStudentData();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete student!");
                }
                
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error deleting student: " + e.getMessage());
            }
        }
    }
    
    private Student getStudentById(int id) {
        String query = "SELECT id, name, roll_number, email, course, semester, phone FROM students WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("roll_number"),
                        rs.getString("email"),
                        rs.getString("course"),
                        rs.getInt("semester"),
                        rs.getString("phone"));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}