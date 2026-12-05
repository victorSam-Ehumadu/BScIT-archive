import java.io.*;
import java.net.*;
import java.util.Scanner;

public class GradeClient {
    public static void main(String[] args) {
        try {
            // TODO C1 [3]
            Socket socket = new Socket("localhost", 5000);

            // TODO C2 [4]
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            Scanner sc = new Scanner(System.in);

            String input;

            // TODO C3 [5]
            while (true) {
                System.out.print("Enter mark (or exit): ");
                input = sc.nextLine();
                out.println(input);

                if (input.equalsIgnoreCase("exit")) {
                    break;
                }

                String reply = in.readLine();
                System.out.println("Server reply: " + reply);
            }

            // TODO C4 [2]
            in.close();
            out.close();
            socket.close();
            sc.close();

        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }
}