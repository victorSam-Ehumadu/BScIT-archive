// ============================================================
// ACTIVITY 4: TWO-WAY CHAT APPLICATION
// CLIENT PROGRAM
// ============================================================

import java.io.BufferedReader;       // Reads a full line of text.
import java.io.IOException;          // Networking and I/O errors.
import java.io.InputStreamReader;    // Converts bytes into characters.
import java.io.PrintWriter;          // Sends text to the server.
import java.net.Socket;              // Connects to the server.

// Save this file as ChatAppClient.java (the name must match the class).
public class ChatAppClient {

    public static void main(String[] args) {

        // localhost = the computer this program is running on.
        final String SERVER_ADDRESS = "localhost";

        // Must match the port used by ChatAppServer.
        final int PORT_NUMBER = 9004;

        // Either side may send this word to end the chat.
        final String EXIT_WORD = "BYE";

        System.out.println("Starting the chat client...");
        System.out.println("Connecting to " + SERVER_ADDRESS
                + " on port " + PORT_NUMBER + "...");

        // Reads the messages typed on the keyboard.
        // Created outside try-with-resources, because closing it
        // would also close System.in.
        BufferedReader keyboard = new BufferedReader(
                new InputStreamReader(System.in)
        );

        // try-with-resources closes each resource automatically.
        try (Socket socket = new Socket(SERVER_ADDRESS, PORT_NUMBER)) {

            System.out.println("Connected to the server.");

            // Two resources in one statement, separated by a semicolon.
            // input  = messages from the server.
            // output = messages to the server (true = flush immediately).
            try (BufferedReader input = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );
                 PrintWriter output = new PrintWriter(
                         socket.getOutputStream(), true
                 )) {

                // Read the server's welcome line.
                String welcomeMessage = input.readLine();

                // null means the server closed the connection.
                if (welcomeMessage == null) {
                    System.out.println("The server sent no message.");
                    return;     // The streams and socket still close.
                }

                System.out.println();
                System.out.println("Server: " + welcomeMessage);
                System.out.println();
                System.out.println("You send first. Type "
                        + EXIT_WORD + " to end the chat.");
                System.out.println();

                boolean chatting = true;

                // One turn per repetition: send a message, receive a reply.
                // The server does these two steps in the opposite order,
                // so the programs take turns instead of both waiting.
                while (chatting) {

                    // print() keeps the cursor on the same line.
                    System.out.print("You: ");
                    String clientMessage = keyboard.readLine();

                    // null means keyboard input ended (Ctrl+Z).
                    // Warn the server so it does not keep waiting.
                    if (clientMessage == null) {
                        System.out.println();
                        System.out.println("Keyboard input has ended.");
                        output.println(EXIT_WORD);
                        break;
                    }

                    // println() adds the line ending that readLine() needs.
                    output.println(clientMessage);

                    // Blocks until the server replies.
                    String serverMessage = input.readLine();

                    // null means the server closed the connection.
                    if (serverMessage == null) {
                        System.out.println("The server closed the connection.");
                        break;
                    }

                    System.out.println("Server: " + serverMessage);

                    // equalsIgnoreCase() accepts BYE, bye or Bye.
                    // Never use == to compare String contents.
                    if (clientMessage.trim().equalsIgnoreCase(EXIT_WORD)) {
                        System.out.println("You have left the chat.");
                        chatting = false;
                        continue;   // Skip the check below.
                    }

                    // The server may also end the chat.
                    if (serverMessage.trim().equalsIgnoreCase(EXIT_WORD)) {
                        System.out.println("The server has ended the chat.");
                        chatting = false;
                    }

                    System.out.println();
                }
            }   // The reader and writer are closed here.

        } catch (IOException error) {

            // Usually caused by running the client before the server.
            System.out.println("Client error: " + error.getMessage());
            System.out.println("Make sure ChatAppServer is running first.");
            error.printStackTrace();
        }

        // The socket is closed here.
        System.out.println("The client program has ended.");
    }
}
