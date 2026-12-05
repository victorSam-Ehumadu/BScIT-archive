class student{
    String name;
    int age;
    String favSubject;
    boolean isGraduated;

    student(String Name, int age, String favSubject, boolean isGraduated) {
        this.name = Name;
        this.age = age;
        this.favSubject = favSubject;
        this.isGraduated = isGraduated;
        
    }

    void displayInfo() {
        System.out.println("Hello, my name is " + name);
        System.out.println("I am " + age + " years old.");
        System.out.println("My favourite subject is " + favSubject);
        System.out.println("Have I graduated yet? " + isGraduated);
    }


}

public class StudentInfo {
    public static void main(String[] args) {
        student student1 = new student("Alice", 20, "Programming", false);
        student1.displayInfo();
        
    }
}