// ============================================================
// ACTIVITY 2: CASE-INSENSITIVE COMMAND SERVER
// SERVER PROGRAM
// ============================================================

// BufferedReader reads text sent by the client.
import java.io.BufferedReader;

// IOException represents input/output and networking errors.
import java.io.IOException;

// InputStreamReader converts bytes into characters.
import java.io.InputStreamReader;

// PrintWriter sends text to the client.
import java.io.PrintWriter;

// ServerSocket listens for incoming client connections.
import java.net.ServerSocket;

// Socket represents the connection to a client.
import java.net.Socket;

// LocalDateTime allows us to retrieve the current date and time.
import java.time.LocalDateTime;

/*
 * The public class name must match the filename.
 *
 * Save this file as CommandServer.java.
 */
public class CommandServer {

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
            // STEP 1: CREATE THE SERVER SOCKET
            // =================================================

            /*
             * Create a ServerSocket that listens on port 9002.
             *
             * The client must connect to this same port.
             */
            ServerSocket serverSocket = new ServerSocket(9002);

            System.out.println("Server started.");
            System.out.println("Waiting for a client...");


            // =================================================
            // STEP 2: ACCEPT A CLIENT CONNECTION
            // =================================================

            /*
             * accept() waits until a client connects.
             *
             * It returns a Socket that the server uses
             * to communicate with that client.
             */
            Socket clientSocket = serverSocket.accept();

            System.out.println("Client connected.");


            // =================================================
            // STEP 3: CREATE THE INPUT AND OUTPUT STREAMS
            // =================================================

            /*
             * getInputStream() receives bytes from the client.
             *
             * InputStreamReader converts bytes into characters.
             *
             * BufferedReader allows us to read a complete line
             * using readLine().
             */
            BufferedReader input = new BufferedReader(
                    new InputStreamReader(clientSocket.getInputStream())
            );

            /*
             * PrintWriter sends text to the client.
             *
             * true enables automatic flushing when println()
             * is called, so the response is sent immediately.
             *
             * println() also adds a line ending, allowing the
             * client's readLine() to read a complete line.
             */
            PrintWriter output = new PrintWriter(
                    clientSocket.getOutputStream(), true
            );


            // =================================================
            // STEP 4: RECEIVE COMMANDS AND SEND RESPONSES
            // =================================================

            // Keep communicating until the client sends QUIT.
            boolean running = true;

            // Repeat while running is true.
            while (running) {

                /*
                 * Wait for a line of text from the client.
                 *
                 * readLine() is a blocking method:
                 * the program waits for input.
                 */
                String command = input.readLine();

                /*
                 * null means the client has ended its output.
                 *
                 * Stop the loop because there is no command
                 * to process.
                 */
                if (command == null) {
                    break;
                }

                /*
                 * Show the original command.
                 *
                 * The square brackets make spaces before and
                 * after the command easier to see.
                 */
                System.out.println("Received: [" + command + "]");

                /*
                 * trim() removes leading and trailing spaces.
                 *
                 * toUpperCase() converts the command to uppercase.
                 *
                 * Example:
                 * "  hElLo  " becomes "HELLO".
                 */
                command = command.trim().toUpperCase();

                // Show the command after cleaning.
                System.out.println("After cleaning: [" + command + "]");

                /*
                 * equals() compares the contents of Strings.
                 *
                 * The command is now uppercase, so compare it
                 * with the uppercase command names.
                 *
                 * Do not use == to compare String contents.
                 */
                if (command.equals("HELLO")) {

                    // Send a greeting to the client.
                    output.println("Hello, client!");

                } else if (command.equals("DATE")) {

                    /*
                     * LocalDateTime.now() retrieves the current
                     * date and time from the server's computer.
                     *
                     * Store the result in a LocalDateTime variable.
                     */
                    LocalDateTime currentDateTime = LocalDateTime.now();

                    /*
                     * Send the current date and time to the client.
                     *
                     * println() converts the value to text
                     * and sends it with a line ending.
                     *
                     * Example:
                     * 2026-09-13T18:30:45
                     *
                     * T separates the date from the time.
                     */
                    output.println(currentDateTime);

                } else if (command.equals("QUIT")) {

                    // Send the final response before ending the loop.
                    output.println("Connection closed.");

                    // The loop stops when running becomes false.
                    running = false;

                } else {

                    // Respond to any unrecognised command.
                    output.println("Invalid command.");
                }
            }


            // =================================================
            // STEP 5: CLOSE THE STREAMS AND SOCKETS
            // =================================================

            // Close the writer used to send responses.
            output.close();

            // Close the reader used to receive commands.
            input.close();

            // Close the connection to the client.
            clientSocket.close();

            // Close the server's listening socket.
            serverSocket.close();

            System.out.println("Server stopped.");


        } catch (IOException error) {

            /*
             * Handle input/output and networking errors.
             *
             * getMessage() returns a description of the error.
             */
            System.out.println("Server error: " + error.getMessage());
        }
    }
}