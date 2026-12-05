import java.util.*;

public class Student {
    
    private String studentID;
    private String fullName;
    private String courseName;
    private int enrollmentYear;
    private double tuitionFee;

    // 1. Default Constructor
    public Student() {

        this.studentID = "Unknown";
        this.fullName = "Unknown";
        this.courseName = "Unknown";
        this.enrollmentYear = 0;
        this.tuitionFee = 0.0;

    }

    // 2. Parameterised Constructor
    public Student(String studentID, String fullName, String courseName, int enrollmentYear, double tuitionFee) {

        this.studentID = studentID;
        this.fullName = fullName;
        this.courseName = courseName;
        this.enrollmentYear = enrollmentYear;
        this.tuitionFee = tuitionFee;

    }

    // 3. Copy Constructor
    public Student(Student other) {
        if (other != null) {
            this.studentID = other.studentID;
            this.fullName = other.fullName;
            this.courseName = other.courseName;
            this.enrollmentYear = other.enrollmentYear;
            this.tuitionFee = other.tuitionFee;
        }
    }

    // 4/5 Getter and Setter for all variable
    public String getStudID() { return studentID; }
    public void setStudID(String studentID) {this.studentID = studentID;}

    public String getfullName() { return fullName; }
    public void setfullName(String fullName) {this.fullName = fullName;}

    public String getcourseName() { return courseName; }
    public void setcourseName (String courseName) {this.courseName = courseName;}

    public int getEnrollmentYear() { return enrollmentYear; }
    public void setEnrollmentYear(int enrollmentYear) {this.enrollmentYear = enrollmentYear;}

    public double getTuitionFee() { return tuitionFee; }
    public void setTuitionFee (double tuitionFee) {this.tuitionFee = tuitionFee;}

    // Logic to check if this student's course matches the "other" student's course
    public boolean isSameCourse(Student other) {
        if (other == null) return false;
        return this.courseName.equalsIgnoreCase(other.getcourseName());
    }

    // Logic to calculate how many years the student has been enrolled.
    public int getYearEnrolled() {
        return 2026 - this.enrollmentYear;
    }

    // Return a neatly formatted string representation of all details including years enrolled
    @Override
    public String toString() {
        return "Student ID: " + studentID + 
            ", Full Name: " + fullName + 
            ", Course Name: " + courseName + 
            ", Enrollment Year: " + enrollmentYear + 
            ", Tuition Fee: R" + tuitionFee + 
            ", Years Enrolled: " + getYearEnrolled() + " years";
    }

    public static void main(String[] args) {
        Student student1 = new Student("S101", "Victor", "BScIT", 2024, 20200.00);
        Student student2 = new Student("S102", "Rick", "BScIT", 2025, 10200.00);

        Student student3 = new Student();
        student3.setfullName("Sade Johnson");
        student3.setcourseName("UI/UX Design");
        student3.setEnrollmentYear(2024);

        Student student4 = new Student(student1);

        ArrayList<Student> register = new ArrayList<>();
        register.add(student1);
        register.add(student2);
        register.add(student3);
        register.add(student4);

        System.out.println("--- Display All Students in the Register ---");
        for (int i = 0; i < register.size(); i++) {
            System.out.println(register.get(i).toString());
        }

    }


}
