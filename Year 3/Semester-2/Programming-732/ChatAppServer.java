// ============================================================
// ACTIVITY 4: TWO-WAY CHAT APPLICATION
// SERVER PROGRAM
// ============================================================

import java.io.BufferedReader;       // Reads a full line of text.
import java.io.IOException;          // Networking and I/O errors.
import java.io.InputStreamReader;    // Converts bytes into characters.
import java.io.PrintWriter;          // Sends text to the client.
import java.net.ServerSocket;        // Listens for client connections.
import java.net.Socket;              // One connection to one client.

// Save this file as ChatAppServer.java (the name must match the class).
public class ChatAppServer {

    public static void main(String[] args) {

        // The client must connect to this same port.
        final int PORT_NUMBER = 9004;

        // Either side may send this word to end the chat.
        final String EXIT_WORD = "BYE";

        System.out.println("Starting the chat server...");

        // Reads the replies typed on the server's keyboard.
        // Created outside try-with-resources, because closing it
        // would also close System.in.
        BufferedReader keyboard = new BufferedReader(
                new InputStreamReader(System.in)
        );

        // try-with-resources closes each resource automatically.
        try (ServerSocket serverSocket = new ServerSocket(PORT_NUMBER)) {

            System.out.println("Listening on port " + PORT_NUMBER + ".");
            System.out.println("Waiting for a client to connect...");

            // accept() blocks until a client connects.
            try (Socket clientSocket = serverSocket.accept()) {

                System.out.println("A client has connected.");
                System.out.println("Client address: " + clientSocket.getInetAddress());
                System.out.println("Client port: " + clientSocket.getPort());

                // Two resources in one statement, separated by a semicolon.
                // input  = messages from the client.
                // output = messages to the client (true = flush immediately).
                try (

                    BufferedReader input = new BufferedReader(
                        new InputStreamReader(clientSocket.getInputStream())
                    );

                    PrintWriter output = new PrintWriter(
                        clientSocket.getOutputStream(), true
                    );
                ) 
                {

                    // println() adds the line ending that readLine() needs.
                    output.println("Welcome to the chat server. Type "
                            + EXIT_WORD + " to leave.");

                    System.out.println();
                    System.out.println("Chat started. The client sends first.");
                    System.out.println("Reply with " + EXIT_WORD + " to end the chat.");
                    System.out.println();

                    boolean chatting = true;

                    // One turn per repetition: receive a message, send a reply.
                    // The client does these two steps in the opposite order,
                    // so the programs take turns instead of both waiting.
                    while (chatting) {

                        // Blocks until the client sends a line.
                        String clientMessage = input.readLine();

                        // null means the client closed the connection.
                        if (clientMessage == null) {
                            System.out.println("The client closed the connection.");
                            break;
                        }

                        System.out.println("Client: " + clientMessage);

                        // equalsIgnoreCase() accepts BYE, bye or Bye.
                        // Never use == to compare String contents.
                        if (clientMessage.trim().equalsIgnoreCase(EXIT_WORD)) {
                            output.println("Goodbye!");
                            System.out.println("Server: Goodbye!");
                            System.out.println("The client has left the chat.");
                            chatting = false;
                            continue;   // Skip the reply step.
                        }

                        // print() keeps the cursor on the same line.
                        System.out.print("Server reply: ");
                        String serverMessage = keyboard.readLine();

                        // null means keyboard input ended (Ctrl+Z).
                        // Warn the client so it does not keep waiting.
                        if (serverMessage == null) {
                            System.out.println();
                            System.out.println("Keyboard input has ended.");
                            output.println(EXIT_WORD);
                            break;
                        }

                        output.println(serverMessage);

                        // The exit word was already sent, so the client
                        // can read it and stop as well.
                        if (serverMessage.trim().equalsIgnoreCase(EXIT_WORD)) {
                            System.out.println("The server has ended the chat.");
                            chatting = false;
                        }
                    }
                }   // The reader and writer are closed here.
            }       // The client socket is closed here.

            System.out.println("The client connection has been closed.");

        } catch (IOException error) {

            // Runs if port 9004 is in use, or the client disconnects
            // unexpectedly, or data cannot be sent.
            System.out.println("Server error: " + error.getMessage());
            error.printStackTrace();
        }

        // The server socket is closed here.
        System.out.println("The server has stopped.");
    }
}