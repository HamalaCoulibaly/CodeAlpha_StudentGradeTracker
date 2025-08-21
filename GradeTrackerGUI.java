import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;


public class GradeTrackerGUI extends JFrame {
    private List<Student> students;
    private DefaultListModel<Student> studentListModel;
    private JList<Student> studentList;
    private DefaultTableModel gradeTableModel;
    private JTable gradeTable;
    private JTextArea statisticsArea;
    
    // input components
    private JTextField nameField;
    private JTextField idField;
    private JTextField gradeField;
    
    public GradeTrackerGUI() {
        students = new ArrayList<>();
        initializeGUI();
        loadSampleData();
        updateDisplay();
    }
    
    private void initializeGUI() {
        setTitle("Student Grade Tracker - CodeAlpha Internship");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // main panels
        JPanel leftPanel = createLeftPanel();
        JPanel centerPanel = createCenterPanel();
        JPanel rightPanel = createRightPanel();
        JPanel bottomPanel = createBottomPanel();
        
        // add panels to main frame
        add(leftPanel, BorderLayout.WEST);
        add(centerPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);
        
        // set window properties
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setResizable(true);
        
        // set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private JPanel createLeftPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Student Management"));
        panel.setPreferredSize(new Dimension(300, 0));
        
        // student input form
        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // name input
        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(new JLabel("Student Name:"), gbc);
        gbc.gridx = 1;
        nameField = new JTextField(15);
        inputPanel.add(nameField, gbc);
        
        // ID input
        gbc.gridx = 0; gbc.gridy = 1;
        inputPanel.add(new JLabel("Student ID:"), gbc);
        gbc.gridx = 1;
        idField = new JTextField(15);
        inputPanel.add(idField, gbc);
        
        // add student button
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JButton addStudentBtn = new JButton("Add Student");
        addStudentBtn.addActionListener(e -> addStudent());
        inputPanel.add(addStudentBtn, gbc);
        
        // student list
        studentListModel = new DefaultListModel<>();
        studentList = new JList<>(studentListModel);
        studentList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentList.addListSelectionListener(e -> updateGradeTable());
        
        JScrollPane listScrollPane = new JScrollPane(studentList);
        listScrollPane.setPreferredSize(new Dimension(280, 200));
        listScrollPane.setBorder(BorderFactory.createTitledBorder("Students"));
        
        // remove student button
        JButton removeStudentBtn = new JButton("Remove Selected Student");
        removeStudentBtn.addActionListener(e -> removeStudent());
        
        panel.add(inputPanel, BorderLayout.NORTH);
        panel.add(listScrollPane, BorderLayout.CENTER);
        panel.add(removeStudentBtn, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Grade Management"));
        
        // grade input panel
        JPanel gradeInputPanel = new JPanel(new FlowLayout());
        gradeInputPanel.add(new JLabel("Add Grade:"));
        gradeField = new JTextField(8);
        gradeInputPanel.add(gradeField);
        
        JButton addGradeBtn = new JButton("Add Grade");
        addGradeBtn.addActionListener(e -> addGrade());
        gradeInputPanel.add(addGradeBtn);
        
        JButton removeGradeBtn = new JButton("Remove Selected Grade");
        removeGradeBtn.addActionListener(e -> removeGrade());
        gradeInputPanel.add(removeGradeBtn);
        
        // grade table
        String[] columnNames = {"Grade #", "Score", "Letter Grade"};
        gradeTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        gradeTable = new JTable(gradeTableModel);
        gradeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        gradeTable.getTableHeader().setReorderingAllowed(false);
        
        JScrollPane tableScrollPane = new JScrollPane(gradeTable);
        tableScrollPane.setPreferredSize(new Dimension(400, 300));
        
        panel.add(gradeInputPanel, BorderLayout.NORTH);
        panel.add(tableScrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createRightPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Statistics & Reports"));
        panel.setPreferredSize(new Dimension(350, 0));
        
        // statistics text area
        statisticsArea = new JTextArea();
        statisticsArea.setEditable(false);
        statisticsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        statisticsArea.setBackground(getBackground());
        
        JScrollPane statsScrollPane = new JScrollPane(statisticsArea);
        statsScrollPane.setPreferredSize(new Dimension(330, 400));
        
        // buttons panel
        JPanel buttonPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        
        JButton refreshBtn = new JButton("Refresh Statistics");
        refreshBtn.addActionListener(e -> updateStatistics());
        
        JButton exportBtn = new JButton("Export Report");
        exportBtn.addActionListener(e -> exportReport());
        
        JButton aboutBtn = new JButton("About");
        aboutBtn.addActionListener(e -> showAbout());
        
        buttonPanel.add(refreshBtn);
        buttonPanel.add(exportBtn);
        buttonPanel.add(aboutBtn);
        
        panel.add(statsScrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEtchedBorder());
        
        JLabel statusLabel = new JLabel("Student Grade Tracker");
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 11));
        
        panel.add(statusLabel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void addStudent() {
        String name = nameField.getText().trim();
        String id = idField.getText().trim();
        
        if (name.isEmpty() || id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both name and ID!", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // check if ID already exists
        if (findStudentById(id) != null) {
            JOptionPane.showMessageDialog(this, "Student ID already exists!", "Duplicate ID", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        students.add(new Student(name, id));
        nameField.setText("");
        idField.setText("");
        updateDisplay();
        
        JOptionPane.showMessageDialog(this, "Student " + name + " added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void removeStudent() {
        Student selected = studentList.getSelectedValue();
        if (selected != null) {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to remove " + selected.getName() + "?", 
                "Confirm Removal", JOptionPane.YES_NO_OPTION);
                
            if (confirm == JOptionPane.YES_OPTION) {
                students.remove(selected);
                updateDisplay();
                JOptionPane.showMessageDialog(this, "Student removed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a student to remove!", "No Selection", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void addGrade() {
        Student selected = studentList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a student first!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String gradeText = gradeField.getText().trim();
        if (gradeText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a grade!", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            double grade = Double.parseDouble(gradeText);
            selected.addGrade(grade);
            gradeField.setText("");
            updateDisplay();
            JOptionPane.showMessageDialog(this, "Grade " + grade + " added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number!", "Invalid Grade", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid Grade", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void removeGrade() {
        Student selected = studentList.getSelectedValue();
        int gradeIndex = gradeTable.getSelectedRow();
        
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a student!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (gradeIndex == -1) {
            JOptionPane.showMessageDialog(this, "Please select a grade to remove!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to remove this grade?", 
            "Confirm Removal", JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            selected.removeGrade(gradeIndex);
            updateDisplay();
            JOptionPane.showMessageDialog(this, "Grade removed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void updateDisplay() {
        updateStudentList();
        updateGradeTable();
        updateStatistics();
    }
    
    private void updateStudentList() {
        studentListModel.clear();
        for (Student student : students) {
            studentListModel.addElement(student);
        }
    }
    
    private void updateGradeTable() {
        gradeTableModel.setRowCount(0);
        
        Student selected = studentList.getSelectedValue();
        if (selected != null) {
            List<Double> grades = selected.getGrades();
            for (int i = 0; i < grades.size(); i++) {
                double grade = grades.get(i);
                String letterGrade = getLetterGrade(grade);
                gradeTableModel.addRow(new Object[]{i + 1, grade, letterGrade});
            }
        }
    }
    
    private void updateStatistics() {
        StringBuilder stats = new StringBuilder();
        
        if (students.isEmpty()) {
            stats.append("No students in the system.");
        } else {
            List<Student> studentsWithGrades = students.stream()
                    .filter(s -> s.getTotalGrades() > 0)
                    .collect(Collectors.toList());
            
            stats.append("=== GENERAL STATISTICS ===\n\n");
            stats.append("Total Students: ").append(students.size()).append("\n");
            stats.append("Students with Grades: ").append(studentsWithGrades.size()).append("\n\n");
            
            if (!studentsWithGrades.isEmpty()) {
                double classAverage = studentsWithGrades.stream()
                        .mapToDouble(Student::getAverageGrade)
                        .average().orElse(0.0);
                        
                double highestGrade = studentsWithGrades.stream()
                        .mapToDouble(Student::getHighestGrade)
                        .max().orElse(0.0);
                        
                double lowestGrade = studentsWithGrades.stream()
                        .mapToDouble(Student::getLowestGrade)
                        .min().orElse(0.0);
                
                Student topStudent = studentsWithGrades.stream()
                        .max(Comparator.comparing(Student::getAverageGrade))
                        .orElse(null);
                
                stats.append("=== CLASS PERFORMANCE ===\n\n");
                stats.append(String.format("Class Average: %.2f\n", classAverage));
                stats.append(String.format("Highest Grade: %.2f\n", highestGrade));
                stats.append(String.format("Lowest Grade: %.2f\n", lowestGrade));
                if (topStudent != null) {
                    stats.append(String.format("Top Student: %s (%.2f)\n\n", 
                               topStudent.getName(), topStudent.getAverageGrade()));
                }
                
                // selected student details
                Student selected = studentList.getSelectedValue();
                if (selected != null && selected.getTotalGrades() > 0) {
                    stats.append("=== SELECTED STUDENT ===\n\n");
                    stats.append("Name: ").append(selected.getName()).append("\n");
                    stats.append("ID: ").append(selected.getStudentId()).append("\n");
                    stats.append("Total Grades: ").append(selected.getTotalGrades()).append("\n");
                    stats.append(String.format("Average: %.2f\n", selected.getAverageGrade()));
                    stats.append(String.format("Highest: %.2f\n", selected.getHighestGrade()));
                    stats.append(String.format("Lowest: %.2f\n", selected.getLowestGrade()));
                    stats.append("Letter Grade: ").append(selected.getLetterGrade()).append("\n");
                }
            }
        }
        
        statisticsArea.setText(stats.toString());
        statisticsArea.setCaretPosition(0);
    }
    
    private void exportReport() {
        if (students.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No data to export!", "No Data", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        StringBuilder report = new StringBuilder();
        report.append("STUDENT GRADE TRACKER REPORT\n");
        report.append("========================================\n\n");
        
        for (Student student : students) {
            report.append("Student: ").append(student.getName()).append("\n");
            report.append("ID: ").append(student.getStudentId()).append("\n");
            report.append("Grades: ").append(student.getGrades()).append("\n");
            if (student.getTotalGrades() > 0) {
                report.append(String.format("Average: %.2f\n", student.getAverageGrade()));
                report.append("Letter Grade: ").append(student.getLetterGrade()).append("\n");
            }
            report.append("----------------------------------------\n");
        }
        
        JTextArea textArea = new JTextArea(report.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(600, 400));
        
        JOptionPane.showMessageDialog(this, scrollPane, "Student Grade Report", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showAbout() {
        String about = "Student Grade Tracker\n\n" +
                      "Features:\n" +
                      "• Add and manage students\n" +
                      "• Track individual grades\n" +
                      "• Calculate statistics\n" +
                      "• Professional GUI interface\n\n" +
                      "Technologies: Java Swing, OOP Principles\n" +
                      "Author: Cheickna";
        
        JOptionPane.showMessageDialog(this, about, "About", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private Student findStudentById(String id) {
        return students.stream()
                .filter(student -> student.getStudentId().equals(id))
                .findFirst()
                .orElse(null);
    }
    
    private String getLetterGrade(double grade) {
        if (grade >= 90) return "A";
        else if (grade >= 80) return "B";
        else if (grade >= 70) return "C";
        else if (grade >= 60) return "D";
        else return "F";
    }
    
    private void loadSampleData() {
        // Add sample data for demonstration
        students.add(new Student("Coulibaly Cheick", "STU001"));
        students.add(new Student("Mohamed Sire", "STU002"));
        students.add(new Student("Adnane Benta", "STU003"));
        
        // Add sample grades
        students.get(0).addGrade(85.5);
        students.get(0).addGrade(92.0);
        students.get(0).addGrade(78.5);
        
        students.get(1).addGrade(90.0);
        students.get(1).addGrade(87.5);
        
        students.get(2).addGrade(95.0);
        students.get(2).addGrade(88.0);
        students.get(2).addGrade(91.5);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            new GradeTrackerGUI().setVisible(true);
        });
    }
}