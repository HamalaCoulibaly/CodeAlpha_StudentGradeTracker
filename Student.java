import java.util.ArrayList;
import java.util.List;

class Student {
    private String name;
    private String studentId;
    private List<Double> grades;
    
    public Student(String name, String studentId) {
        this.name = name;
        this.studentId = studentId;
        this.grades = new ArrayList<>();
    }
    
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getStudentId() {
        return studentId;
    }
    
    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }
    
    public List<Double> getGrades() {
        return new ArrayList<>(grades); 
    }
    
    public void addGrade(double grade) {
        if (grade >= 0 && grade <= 100) {
            grades.add(grade);
        } else {
            throw new IllegalArgumentException("Grade must be between 0 and 100");
        }
    }
    
    public void removeGrade(int index) {
        if (index >= 0 && index < grades.size()) {
            grades.remove(index);
        }
    }
    
    public double getAverageGrade() {
        if (grades.isEmpty()) {
            return 0.0;
        }
        return grades.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }
    
    public double getHighestGrade() {
        return grades.stream().mapToDouble(Double::doubleValue).max().orElse(0.0);
    }
    
    public double getLowestGrade() {
        return grades.stream().mapToDouble(Double::doubleValue).min().orElse(0.0);
    }
    
    public String getLetterGrade() {
        double avg = getAverageGrade();
        if (avg >= 90) return "A";
        else if (avg >= 80) return "B";
        else if (avg >= 70) return "C";
        else if (avg >= 60) return "D";
        else return "F";
    }
    
    public int getTotalGrades() {
        return grades.size();
    }
    
    @Override
    public String toString() {
        return String.format("Student{ID='%s', Name='%s', Grades=%d, Average=%.2f}", 
                           studentId, name, getTotalGrades(), getAverageGrade());
    }
}