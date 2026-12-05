import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

// 1. Create a class called RegistrationProcessor that extends Thread
class RegistrationProcessor extends Thread {

    String[] registrations = {
        "402500001 - Sarah Mokoena - Diploma in IT",
        "402500002 - John Smith - Higher Certificate in IT",
        "402500003 - Naledi Khumalo - BSc IT",
        "402500004 - Peter Adams - Diploma in IT",
        "402500005 - Thabo Ndlovu - BSc IT"
    };

    // 2. Override the run() method
    @Override
    public void run() {

        try {
            FileWriter fw = new FileWriter("registration.txt");
            BufferedWriter bw = new BufferedWriter(fw);

            for (String reg : registrations) {
                System.out.println(reg);

                bw.write(reg);
                bw.newLine();
            }

            bw.close();
            
        } catch (IOException e) {
            System.out.println("Error: " + e);
        }
        
    }
}

public class StudentRegistrationSystem {
    public static void main(String[] args) {
        RegistrationProcessor thread = new RegistrationProcessor();
        thread.start();

        System.out.println("Main application continues running...");
    }
}