import java.util.Scanner;

class Person {

    String name;
    int age;

    // constructor to initialize an object data
    public Person(String name, int age){
        this.name = name;
        this.age = age;
    }

    
    public void displayPerson(){
        System.out.println("PERSON DETAILS:");
        System.out.println("Name: " + name);
        System.out.println("Age: " + age);
        
    }
}

class Student extends Person {

    String studentNumber;

    public Student(String name, int age, String studentNumber) {
        super(name, age);

        this.studentNumber = studentNumber;
    }

    public void displayStudent(){
        displayPerson();
        System.out.println("Student Number: " + studentNumber);
    }

}

public class Main{
    public static void main(String [] args) {
        Scanner input = new Scanner(System.in);

        System.out.println("Enter your name: ");
        String name = input.nextLine();
        System.out.println("Enter your age: ");
        int age = input.nextInt();
        input.nextLine(); // Consume the newline character
        System.out.println("Enter your student number: ");
        String studentNumber = input.nextLine();

        Student student = new Student(name, age, studentNumber);
        student.displayPerson();
        System.out.println();
        student.displayStudent();

        input.close();
    }
}