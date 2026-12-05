import java.io.*;
import java.net.*;

public class GradeServer {
    public static void main(String[] args) {
        try {
            // TODO S1 [2]
            ServerSocket serverSocket = new ServerSocket(5000);
            System.out.println("Grade server started...");

            // TODO S2 [3] + S3 [4]
            while (true) {
                Socket client = serverSocket.accept();
                System.out.println("Client connected: " + client.getInetAddress());

                ClientHandler handler = new ClientHandler(client);
                Thread thread = new Thread(handler);
                thread.start();
            }

            

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }

        
    }
}

class ClientHandler implements Runnable {
    private Socket socket;

    // TODO H1 [2]
    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            // TODO H2 [3]
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            String line;

            // TODO H3 [1] + H4 [4] + H5 [2]
            while ((line = in.readLine())!= null &&!line.equalsIgnoreCase("exit")) {
                try {
                    int mark = Integer.parseInt(line.trim());
                    String grade;
                    if (mark >= 75) grade = "Distinction";
                    else if (mark >= 50) grade = "Pass";
                    else if (mark >= 0) grade = "Fail";
                    else grade = "Invalid mark";

                    if (mark < 0 || mark > 100) grade = "Invalid mark";

                    out.println(grade);

                } catch (NumberFormatException e) {
                    out.println("Invalid mark");
                }

                
            }

            

        } catch (IOException e) {
            System.out.println("Handler error: " + e.getMessage());
        } finally {
            // TODO H6 [1]
            try {
                if (socket!= null &&!socket.isClosed()) {
                    socket.close();
                }
            } catch (IOException e) {
                System.out.println("Error closing socket: " + e.getMessage());
            }

            
        }

        
    }

    
}