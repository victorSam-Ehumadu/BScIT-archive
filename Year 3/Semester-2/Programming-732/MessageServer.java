// ============================================================
// ACTIVITY 1: BASIC TCP CLIENT-SERVER MESSAGE
// SERVER PROGRAM
// ============================================================

// Import the IOException class.
//
// IOException represents input/output errors that may occur
// when the program creates sockets, accepts connections,
// sends information or closes networking resources.
import java.io.IOException;

// Import PrintWriter.
//
// PrintWriter allows the server to send text to the client
// through the socket's output stream.
import java.io.PrintWriter;

// Import ServerSocket.
//
// ServerSocket allows a Java program to listen for incoming
// client connections on a specific port.
import java.net.ServerSocket;

// Import Socket.
//
// Socket represents the connection between the server
// and one connected client.
import java.net.Socket;


/*
 * The name of the public class must match the filename.
 *
 * Therefore, this program must be saved as:
 *
 * MessageServer.java
 */
public class MessageServer {

    /*
     * The main() method is the starting point of the program.
     *
     * Method syntax:
     *
     * public static void main(String[] args)
     *
     * public:
     * The method can be accessed by the Java Virtual Machine.
     *
     * static:
     * The method belongs to the class. Java does not need to
     * create a MessageServer object before running it.
     *
     * void:
     * The method does not return a value.
     *
     * String[] args:
     * Stores command-line arguments supplied when the
     * program is started.
     */
    public static void main(String[] args) {

        /*
         * Store the port number used by the server.
         *
         * A port number identifies a particular network
         * application running on a computer.
         *
         * final means that the value cannot be changed after
         * it has been assigned.
         */
        final int PORT_NUMBER = 9001;

        /*
         * Display a message before creating the server.
         */
        System.out.println("Starting the message server...");

        /*
         * TRY-WITH-RESOURCES
         *
         * A try-with-resources statement automatically closes
         * resources when the try block finishes.
         *
         * General syntax:
         *
         * try (ResourceType resource = new ResourceType()) {
         *     // Use the resource
         * }
         *
         * The ServerSocket will be closed automatically,
         * even if an error occurs.
         */
        try (ServerSocket serverSocket = new ServerSocket(PORT_NUMBER)) {

            /*
             * ServerSocket constructor syntax:
             *
             * new ServerSocket(portNumber)
             *
             * PORT_NUMBER specifies the port on which the
             * server will listen for client connections.
             *
             * The server is now listening on port 9001.
             */
            System.out.println(
                    "Server is listening on port " + PORT_NUMBER + "."
            );

            System.out.println("Waiting for a client to connect...");

            /*
             * accept() waits for a client to connect.
             *
             * Method syntax:
             *
             * Socket clientSocket = serverSocket.accept();
             *
             * accept() is a blocking method.
             *
             * This means that the program pauses on this line
             * until a client connects to the server.
             *
             * When a client connects, accept() returns a Socket
             * object representing the connection to that client.
             *
             * The clientSocket is placed inside its own
             * try-with-resources statement so that it is closed
             * automatically after communication is complete.
             */
            
            try (Socket clientSocket = serverSocket.accept()) {

                System.out.println("A client has connected.");

                /*
                 * Display information about the connected client.
                 *
                 * getInetAddress() returns the client's
                 * network address.
                 *
                 * getPort() returns the temporary port number
                 * being used by the client.
                 */
                System.out.println(
                        "Client address: "
                                + clientSocket.getInetAddress()
                );

                System.out.println(
                        "Client port: "
                                + clientSocket.getPort()
                );

                /*
                 * Create a PrintWriter connected to the socket's
                 * output stream.
                 *
                 * Method syntax:
                 *
                 * clientSocket.getOutputStream()
                 *
                 * getOutputStream() returns the stream used to
                 * send data from the server to the client.
                 *
                 * Constructor syntax:
                 *
                 * new PrintWriter(outputStream, autoFlush)
                 *
                 * The second argument is true. This enables
                 * automatic flushing when println() is used.
                 *
                 * Flushing forces the buffered message to be
                 * sent immediately instead of remaining in memory.
                 */
                try (PrintWriter output = new PrintWriter(
                        clientSocket.getOutputStream(),
                        true
                )) {

                    /*
                     * Store the message that will be sent.
                     */
                    String welcomeMessage =
                            "Welcome! You are connected to the server.";

                    /*
                     * println() sends the message followed by
                     * a line-ending character.
                     *
                     * The line ending is important because the
                     * client will use readLine() to read the message.
                     */
                    output.println(welcomeMessage);

                    System.out.println(
                            "Message sent to the client:"
                    );

                    System.out.println(welcomeMessage);
                }

                /*
                 * The PrintWriter is automatically closed here.
                 */
            }

            /*
             * The clientSocket is automatically closed here.
             */
            System.out.println("The client connection has been closed.");

        } catch (IOException error) {

            /*
             * This catch block runs if a networking or
             * input/output error occurs.
             *
             * Examples include:
             *
             * - Port 9001 is already being used.
             * - The client disconnects unexpectedly.
             * - The socket cannot be created.
             * - Data cannot be sent.
             */

            System.out.println(
                    "A networking error occurred on the server."
            );

            /*
             * getMessage() returns a short description
             * of the error.
             */
            System.out.println(
                    "Error message: " + error.getMessage()
            );

            /*
             * printStackTrace() displays detailed error
             * information that can help with debugging.
             */
            error.printStackTrace();
        }

        /*
         * The serverSocket is automatically closed here.
         */
        System.out.println("The server has stopped.");
    }
}