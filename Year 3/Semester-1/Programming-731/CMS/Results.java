class Student {
    String Name;
    Integer StudentID;
    Double Marks;

    Student(String name, Integer studentID, Double marks){
        this.Name = name;
        this.StudentID = studentID;
        this.Marks = marks;
    }

    void displayDetails(){
        System.out.println("Name: " + Name);
        System.out.println("Student ID: " + StudentID);
        System.out.println("Marks: " + Marks);
    }

}

public class Results{
    public static void main(String[] args){
        Student student1 = new Student("Victor", 402309985, 100.00);
        Student student2 = new Student("Gangstalicious", 676767676, 67.67);
        Student student3 = new Student("Niggalicious", 64656465, 12.89);

        student1.displayDetails(); 
        student2.displayDetails(); 
        student3.displayDetails();
    }
}
