import java.util.*;
import java.util.stream.Collectors;

class GradeTracker {
    private List<Student> students;
    private Scanner scanner;
    
    public GradeTracker() {
        this.students = new ArrayList<>();
        this.scanner = new Scanner(System.in);
    }
    
    public void addStudent(String name, String studentId) {
        if (findStudentById(studentId) != null) {
            System.out.println("Error: Student ID " + studentId + " already exists!");
            return;
        }
        students.add(new Student(name, studentId));
        System.out.println("Student " + name + " added successfully!");
    }
    
    public Student findStudentById(String studentId) {
        return students.stream()
                .filter(student -> student.getStudentId().equals(studentId))
                .findFirst()
                .orElse(null);
    }
    
    public void addGradeToStudent(String studentId, double grade) {
        Student student = findStudentById(studentId);
        if (student != null) {
            try {
                student.addGrade(grade);
                System.out.println("Grade " + grade + " added to " + student.getName());
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } else {
            System.out.println("Student not found!");
        }
    }
    
    public void displayStudentSummary(String studentId) {
        Student student = findStudentById(studentId);
        if (student != null) {
            System.out.println("\n=== STUDENT SUMMARY ===");
            System.out.println("Student ID: " + student.getStudentId());
            System.out.println("Name: " + student.getName());
            System.out.println("Total Grades: " + student.getTotalGrades());
            if (student.getTotalGrades() > 0) {
                System.out.println("Grades: " + student.getGrades());
                System.out.printf("Average: %.2f\n", student.getAverageGrade());
                System.out.printf("Highest: %.2f\n", student.getHighestGrade());
                System.out.printf("Lowest: %.2f\n", student.getLowestGrade());
                System.out.println("Letter Grade: " + student.getLetterGrade());
            } else {
                System.out.println("No grades recorded yet.");
            }
            System.out.println("========================\n");
        } else {
            System.out.println("Student not found!");
        }
    }
    
    public void displayAllStudents() {
        if (students.isEmpty()) {
            System.out.println("No students in the system.");
            return;
        }
        
        System.out.println("\n=== ALL STUDENTS SUMMARY ===");
        System.out.printf("%-10s %-20s %-8s %-8s %-8s %-5s\n", 
                         "ID", "Name", "Grades", "Average", "Letter", "Status");
        System.out.println("-".repeat(65));
        
        for (Student student : students) {
            String status = student.getTotalGrades() > 0 ? "Active" : "No Grades";
            System.out.printf("%-10s %-20s %-8d %-8.2f %-8s %-5s\n",
                            student.getStudentId(),
                            student.getName(),
                            student.getTotalGrades(),
                            student.getAverageGrade(),
                            student.getLetterGrade(),
                            status);
        }
        System.out.println("============================\n");
    }
    
    public void displayClassStatistics() {
        List<Student> studentsWithGrades = students.stream()
                .filter(s -> s.getTotalGrades() > 0)
                .collect(Collectors.toList());
                
        if (studentsWithGrades.isEmpty()) {
            System.out.println("No students with grades to calculate statistics.");
            return;
        }
        
        double classAverage = studentsWithGrades.stream()
                .mapToDouble(Student::getAverageGrade)
                .average().orElse(0.0);
                
        double highestClassGrade = studentsWithGrades.stream()
                .mapToDouble(Student::getHighestGrade)
                .max().orElse(0.0);
                
        double lowestClassGrade = studentsWithGrades.stream()
                .mapToDouble(Student::getLowestGrade)
                .min().orElse(0.0);
        
        Student topStudent = studentsWithGrades.stream()
                .max(Comparator.comparing(Student::getAverageGrade))
                .orElse(null);
        
        System.out.println("\n=== CLASS STATISTICS ===");
        System.out.println("Total Students: " + students.size());
        System.out.println("Students with Grades: " + studentsWithGrades.size());
        System.out.printf("Class Average: %.2f\n", classAverage);
        System.out.printf("Highest Grade in Class: %.2f\n", highestClassGrade);
        System.out.printf("Lowest Grade in Class: %.2f\n", lowestClassGrade);
        if (topStudent != null) {
            System.out.println("Top Performing Student: " + topStudent.getName() + 
                             " (Avg: " + String.format("%.2f", topStudent.getAverageGrade()) + ")");
        }
        System.out.println("========================\n");
    }
    
    public void removeStudent(String studentId) {
        Student student = findStudentById(studentId);
        if (student != null) {
            students.remove(student);
            System.out.println("Student " + student.getName() + " removed successfully!");
        } else {
            System.out.println("Student not found!");
        }
    }
    
    public void displayMenu() {
        System.out.println("\n=== STUDENT GRADE TRACKER ===");
        System.out.println("1. Add New Student");
        System.out.println("2. Add Grade to Student");
        System.out.println("3. View Student Summary");
        System.out.println("4. View All Students");
        System.out.println("5. View Class Statistics");
        System.out.println("6. Remove Student");
        System.out.println("7. Exit");
        System.out.print("Choose an option (1-7): ");
    }
    
    public void run() {
        System.out.println("Welcome to Student Grade Tracker!");
    
        
        // for demonstration
        addSampleData();
        
        while (true) {
            displayMenu();
            
            try {
                int choice = Integer.parseInt(scanner.nextLine());
                
                switch (choice) {
                    case 1:
                        handleAddStudent();
                        break;
                    case 2:
                        handleAddGrade();
                        break;
                    case 3:
                        handleViewStudent();
                        break;
                    case 4:
                        displayAllStudents();
                        break;
                    case 5:
                        displayClassStatistics();
                        break;
                    case 6:
                        handleRemoveStudent();
                        break;
                    case 7:
                        System.out.println("Thank you for using Student Grade Tracker!");
    
                        return;
                    default:
                        System.out.println("Invalid option. Please choose 1-7.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }
    
    private void addSampleData() {
        // Add sample students and grades for demonstration
        addStudent("Coulibaly Cheick", "STU001");
        addStudent("Mohamed Sire", "STU002");
        addStudent("Adnane Benta", "STU003");
        
        // Add sample grades
        addGradeToStudent("STU001", 85.5);
        addGradeToStudent("STU001", 92.0);
        addGradeToStudent("STU001", 78.5);
        
        addGradeToStudent("STU002", 90.0);
        addGradeToStudent("STU002", 87.5);
        
        addGradeToStudent("STU003", 95.0);
        addGradeToStudent("STU003", 88.0);
        addGradeToStudent("STU003", 91.5);
        
        System.out.println("Sample data loaded for demonstration purposes.\n");
    }
    
    private void handleAddStudent() {
        System.out.print("Enter student name: ");
        String name = scanner.nextLine().trim();
        
        System.out.print("Enter student ID: ");
        String studentId = scanner.nextLine().trim();
        
        if (!name.isEmpty() && !studentId.isEmpty()) {
            addStudent(name, studentId);
        } else {
            System.out.println("Name and Student ID cannot be empty!");
        }
    }
    
    private void handleAddGrade() {
        System.out.print("Enter student ID: ");
        String studentId = scanner.nextLine().trim();
        
        System.out.print("Enter grade (0-100): ");
        try {
            double grade = Double.parseDouble(scanner.nextLine());
            addGradeToStudent(studentId, grade);
        } catch (NumberFormatException e) {
            System.out.println("Invalid grade format. Please enter a number.");
        }
    }
    
    private void handleViewStudent() {
        System.out.print("Enter student ID: ");
        String studentId = scanner.nextLine().trim();
        displayStudentSummary(studentId);
    }
    
    private void handleRemoveStudent() {
        System.out.print("Enter student ID to remove: ");
        String studentId = scanner.nextLine().trim();
        removeStudent(studentId);
    }
}
