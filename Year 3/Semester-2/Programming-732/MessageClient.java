// ============================================================
// ACTIVITY 1: BASIC TCP CLIENT-SERVER MESSAGE
// CLIENT PROGRAM
// ============================================================

// Import BufferedReader.
//
// BufferedReader allows the client to read a complete line
// of text sent by the server.
import java.io.BufferedReader;

// Import IOException.
//
// IOException represents errors that may occur while
// connecting to the server or receiving information.
import java.io.IOException;

// Import InputStreamReader.
//
// InputStreamReader converts the byte stream received from
// the socket into a character stream.
import java.io.InputStreamReader;

// Import Socket.
//
// Socket allows the client to connect to a server using
// the server's address and port number.
import java.net.Socket;


/*
 * The name of the public class must match the filename.
 *
 * Therefore, this program must be saved as:
 *
 * MessageClient.java
 */
public class MessageClient {

    /*
     * The main() method is the starting point of the
     * client program.
     */
    public static void main(String[] args) {

        /*
         * Store the address of the server.
         *
         * localhost refers to the computer on which the
         * client program is currently running.
         *
         * In this activity, the client and server are
         * running on the same computer.
         */
        final String SERVER_ADDRESS = "localhost";

        /*
         * The client must use the same port number as
         * the server.
         *
         * The server listens on port 9001, so the client
         * must connect to port 9001.
         */
        final int PORT_NUMBER = 9001;

        System.out.println("Starting the message client...");

        System.out.println(
                "Connecting to " + SERVER_ADDRESS
                        + " on port " + PORT_NUMBER + "..."
        );

        /*
         * Create a Socket connection to the server.
         *
         * Socket constructor syntax:
         *
         * new Socket(serverAddress, portNumber)
         *
         * serverAddress:
         * Identifies the computer on which the server is running.
         *
         * portNumber:
         * Identifies the server application to which the client
         * wants to connect.
         *
         * The Socket is placed inside a try-with-resources
         * statement so that it is closed automatically.
         */
        try (Socket socket =
                     new Socket(SERVER_ADDRESS, PORT_NUMBER)) {

            /*
             * If the program reaches this line, the connection
             * to the server was successful.
             */
            System.out.println(
                    "Successfully connected to the server."
            );

            /*
             * socket.getInputStream()
             *
             * Returns the byte stream through which the client
             * receives data from the server.
             *
             * InputStreamReader
             *
             * Converts the incoming bytes into characters.
             *
             * BufferedReader
             *
             * Makes it possible to read a complete line of text
             * by calling the readLine() method.
             */
            try (BufferedReader input = new BufferedReader(
                    new InputStreamReader(
                            socket.getInputStream()
                    )
            )) {

                /*
                 * readLine() waits for and reads one complete
                 * line of text from the server.
                 *
                 * The returned text is stored in
                 * welcomeMessage.
                 *
                 * readLine() may return null if the server closes
                 * the connection without sending information.
                 */
                String welcomeMessage = input.readLine();

                /*
                 * Check whether a message was received.
                 */
                if (welcomeMessage != null) {

                    System.out.println(
                            "Message received from the server:"
                    );

                    System.out.println(welcomeMessage);

                } else {

                    System.out.println(
                            "The server closed the connection "
                                    + "without sending a message."
                    );
                }
            }

            /*
             * The BufferedReader is automatically closed here.
             */
        } catch (IOException error) {

            /*
             * This block runs if the client cannot connect
             * to the server or cannot receive the message.
             *
             * A common cause is running the client before
             * starting the server.
             */
            System.out.println(
                    "The client could not communicate with the server."
            );

            System.out.println(
                    "Make sure MessageServer is running first."
            );

            System.out.println(
                    "Error message: " + error.getMessage()
            );

            error.printStackTrace();
        }

        /*
         * The Socket is automatically closed here.
         */
        System.out.println("The client program has ended.");
    }
}