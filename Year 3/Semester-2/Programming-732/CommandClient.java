// ============================================================
// ACTIVITY 2: CASE-INSENSITIVE COMMAND SERVER
// CLIENT PROGRAM
// ============================================================

// BufferedReader reads keyboard input and server responses.
import java.io.BufferedReader;

// IOException represents input/output and networking errors.
import java.io.IOException;

// InputStreamReader converts bytes into characters.
import java.io.InputStreamReader;

// PrintWriter sends text to the server.
import java.io.PrintWriter;

// Socket establishes a connection to the server.
import java.net.Socket;

/*
 * The public class name must match the filename.
 *
 * Save this file as CommandClient.java.
 */
public class CommandClient {

    // The main() method is the starting point of the program.
    public static void main(String[] args) {

        /*
         * Place networking operations inside a try block.
         *
         * If an IOException occurs, execution moves to
         * the catch block.
         */
        try {

            // =================================================
            // STEP 1: CONNECT TO THE SERVER
            // =================================================

            /*
             * Socket constructor syntax:
             *
             * new Socket(serverAddress, portNumber)
             *
             * localhost means the server runs on this computer.
             *
             * Port 9002 must match the server's port number.
             */
            Socket socket = new Socket("localhost", 9002);

            System.out.println("Connected to the server.");


            // =================================================
            // STEP 2: CREATE THE INPUT AND OUTPUT STREAMS
            // =================================================

            /*
             * Read commands entered using the keyboard.
             *
             * System.in provides keyboard input as bytes.
             *
             * InputStreamReader converts bytes into characters.
             *
             * BufferedReader provides readLine() to read
             * a complete line.
             */
            BufferedReader keyboard = new BufferedReader(
                    new InputStreamReader(System.in)
            );

            /*
             * Create a reader to receive text from the server
             * through the socket's input stream.
             */
            BufferedReader input = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );

            /*
             * Create a writer to send commands to the server.
             *
             * true enables automatic flushing when println()
             * is called.
             */
            PrintWriter output = new PrintWriter(
                    socket.getOutputStream(), true
            );


            // =================================================
            // STEP 3: SEND COMMANDS AND RECEIVE RESPONSES
            // =================================================

            // Display the available commands.
            System.out.println();
            System.out.println("Valid commands:");
            System.out.println("HELLO - Receive a greeting");
            System.out.println("DATE  - Receive the current date and time");
            System.out.println("QUIT  - Close the connection");
            System.out.println();
            System.out.println("Try different letter cases and spaces.");
            System.out.println();

            // Continue until the user enters QUIT.
            boolean running = true;

            // Repeat while running is true.
            while (running) {

                /*
                 * print() keeps the cursor on the same line
                 * so the user can type beside the prompt.
                 */
                System.out.print("Enter a command: ");

                // Read the complete command entered by the user.
                String command = keyboard.readLine();

                // Stop if keyboard input has ended.
                if (command == null) {
                    break;
                }

                /*
                 * Send the command exactly as entered.
                 *
                 * The server will remove surrounding spaces
                 * and convert the command to uppercase.
                 *
                 * println() adds the line ending needed
                 * by the server's readLine().
                 */
                output.println(command);

                /*
                 * Wait for the server's response.
                 *
                 * The client only receives and displays the text.
                 * The server retrieves the date and time when asked.
                 */
                String response = input.readLine();

                /*
                 * null means the server has ended its output
                 * without returning another line.
                 */
                if (response == null) {
                    System.out.println("The server closed the connection.");
                    break;
                }

                // Display the response received from the server.
                System.out.println("Server response: " + response);
                System.out.println();

                /*
                 * Check whether the user entered QUIT.
                 *
                 * trim() removes surrounding spaces.
                 *
                 * equalsIgnoreCase() compares String contents
                 * without treating uppercase and lowercase
                 * letters as different.
                 *
                 * Examples: QUIT, quit, Quit and "  quit  "
                 * will all stop the client.
                 *
                 * The original command has already been sent
                 * unchanged to the server.
                 */
                if (command.trim().equalsIgnoreCase("QUIT")) {
                    running = false;
                }
            }


            // =================================================
            // STEP 4: CLOSE THE STREAMS AND SOCKET
            // =================================================

            // Close the writer used to send commands.
            output.close();

            // Close the reader used to receive responses.
            input.close();

            // Close the connection to the server.
            socket.close();

            /*
             * Close the keyboard reader.
             *
             * This also closes System.in.
             * The program has finished accepting input.
             */
            keyboard.close();

            System.out.println("Client stopped.");


        } catch (IOException error) {

            /*
             * Handle connection or communication errors.
             *
             * A connection error can occur if the server
             * has not been started.
             */
            System.out.println("Client error: " + error.getMessage());
        }
    }
}