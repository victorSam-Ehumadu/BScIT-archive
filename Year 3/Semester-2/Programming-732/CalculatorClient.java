// ============================================================
// ACTIVITY 3: CLIENT-SERVER CALCULATOR
// CLIENT PROGRAM
// ============================================================


// Import BufferedReader.
//
// BufferedReader allows the client to:
//
// 1. Read values entered by the user.
// 2. Read the result returned by the server.
import java.io.BufferedReader;


// Import IOException.
//
// IOException represents errors that may occur while
// connecting, sending information or receiving information.
import java.io.IOException;


// Import InputStreamReader.
//
// InputStreamReader converts byte streams into
// character streams.
import java.io.InputStreamReader;


// Import PrintWriter.
//
// PrintWriter allows the client to send the two values
// to the server.
import java.io.PrintWriter;


// Import Socket.
//
// Socket allows the client to establish a TCP connection
// with the server.
import java.net.Socket;


/*
 * The public class name must match the filename.
 *
 * Save this program as:
 *
 * CalculatorClient.java
 */
public class CalculatorClient {

    /*
     * Store the server address as a constant.
     *
     * localhost means that the client and server are
     * running on the same computer.
     */
    private static final String SERVER_ADDRESS = "localhost";


    /*
     * Store the server's port number.
     *
     * The client and server must use the same port number.
     */
    private static final int PORT_NUMBER = 9003;


    /*
     * The main() method is the starting point of the client.
     */
    public static void main(String[] args) {

        System.out.println("Starting the calculator client...");

        System.out.println(
                "Connecting to " + SERVER_ADDRESS
                        + " on port " + PORT_NUMBER + "..."
        );


        /*
         * Create all the required resources inside one
         * try-with-resources statement.
         */
        try (
                /*
                 * Create a TCP connection to the server.
                 *
                 * Socket constructor syntax:
                 *
                 * new Socket(serverAddress, portNumber)
                 *
                 * SERVER_ADDRESS identifies the computer on
                 * which the server is running.
                 *
                 * PORT_NUMBER identifies the server application
                 * to which the client must connect.
                 */
                Socket socket =
                        new Socket(
                                SERVER_ADDRESS,
                                PORT_NUMBER
                        );


                /*
                 * Create a BufferedReader to read values
                 * entered by the user.
                 *
                 * System.in represents keyboard input.
                 */
                BufferedReader keyboardInput =
                        new BufferedReader(
                                new InputStreamReader(System.in)
                        );


                /*
                 * Create a BufferedReader to receive the
                 * calculated result from the server.
                 */
                BufferedReader serverInput =
                        new BufferedReader(
                                new InputStreamReader(
                                        socket.getInputStream()
                                )
                        );


                /*
                 * Create a PrintWriter to send the two values
                 * to the server.
                 *
                 * true enables automatic flushing.
                 */
                PrintWriter serverOutput =
                        new PrintWriter(
                                socket.getOutputStream(),
                                true
                        )
        ) {

            /*
             * If the program reaches this line, the connection
             * was created successfully.
             */
            System.out.println(
                    "Successfully connected to the server."
            );

            System.out.println();


            /*
             * Ask the user to enter the first number.
             *
             * print() is used so that the user enters the value
             * on the same line as the prompt.
             */
            System.out.print("Enter the first number: ");


            /*
             * readLine() reads the value entered by the user.
             *
             * The value is initially stored as a String.
             *
             * The client does not convert the value to a double.
             * The value will be sent to the server for processing.
             */
            String firstNumberText =
                    keyboardInput.readLine();


            /*
             * Ask the user to enter the second number.
             */
            System.out.print("Enter the second number: ");


            /*
             * Read and store the second value as a String.
             */
            String secondNumberText =
                    keyboardInput.readLine();


            /*
             * Send the first value to the server.
             *
             * println() sends the value followed by a line
             * ending.
             *
             * The line ending allows the server to read the
             * value by calling readLine().
             */
            serverOutput.println(firstNumberText);


            /*
             * Send the second value to the server.
             *
             * The order is important.
             *
             * The client sends:
             *
             * 1. The first number
             * 2. The second number
             *
             * The server must read the values in the same order.
             */
            serverOutput.println(secondNumberText);


            System.out.println();
            System.out.println(
                    "The numbers were sent to the server."
            );

            System.out.println(
                    "Waiting for the server to calculate the total..."
            );


            /*
             * Wait for and receive the server's response.
             *
             * readLine() is a blocking method.
             *
             * The client pauses on this line until:
             *
             * - the server sends a response; or
             * - the server closes the connection.
             */
            String serverResponse =
                    serverInput.readLine();


            /*
             * Check whether a response was received.
             */
            if (serverResponse == null) {

                System.out.println(
                        "The server closed the connection "
                                + "without returning a result."
                );

            } else if (serverResponse.startsWith("ERROR:")) {

                /*
                 * startsWith() checks whether a String begins
                 * with particular text.
                 *
                 * Method syntax:
                 *
                 * stringVariable.startsWith(prefix)
                 *
                 * The server uses ERROR: at the beginning of
                 * all error responses.
                 */
                System.out.println(serverResponse);

            } else {

                /*
                 * If the response is not null and does not start
                 * with ERROR:, it contains the calculated total.
                 *
                 * Display the response in the required format.
                 */
                System.out.println(
                        "The total is: " + serverResponse
                );
            }

        } catch (IOException error) {

            /*
             * This catch block handles networking and
             * input/output errors.
             *
             * A common error occurs when CalculatorClient is
             * started before CalculatorServer.
             */
            System.out.println(
                    "The client could not communicate with the server."
            );

            System.out.println(
                    "Make sure CalculatorServer is running first."
            );

            System.out.println(
                    "Error message: " + error.getMessage()
            );

            error.printStackTrace();
        }

        /*
         * The Socket, BufferedReaders and PrintWriter are
         * automatically closed here.
         */
        System.out.println("The calculator client has stopped.");
    }
}