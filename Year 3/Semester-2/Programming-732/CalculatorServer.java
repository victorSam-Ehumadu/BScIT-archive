// ============================================================
// ACTIVITY 3: CLIENT-SERVER CALCULATOR
// SERVER PROGRAM
// ============================================================


// Import BufferedReader.
//
// BufferedReader allows the server to read complete lines
// of text sent by the client.
import java.io.BufferedReader;


// Import IOException.
//
// IOException represents input/output errors that may occur
// while creating sockets, receiving data or sending data.
import java.io.IOException;


// Import InputStreamReader.
//
// A socket receives information as bytes.
//
// InputStreamReader converts the socket's byte stream into
// a character stream that BufferedReader can read.
import java.io.InputStreamReader;


// Import PrintWriter.
//
// PrintWriter allows the server to send text responses
// to the connected client.
import java.io.PrintWriter;


// Import ServerSocket.
//
// ServerSocket allows the server program to listen for
// incoming client connections on a particular port.
import java.net.ServerSocket;


// Import Socket.
//
// Socket represents the TCP connection between the server
// and a connected client.
import java.net.Socket;


/*
 * The public class name must match the filename.
 *
 * Save this program as:
 *
 * CalculatorServer.java
 */
public class CalculatorServer {

    /*
     * Declare the server's port number as a constant.
     *
     * Access modifier and keyword explanation:
     *
     * private:
     * The variable can only be accessed inside the
     * CalculatorServer class.
     *
     * static:
     * The variable belongs to the class rather than to an
     * individual CalculatorServer object.
     *
     * final:
     * The value cannot be changed after it has been assigned.
     *
     * int:
     * The variable stores a whole number.
     *
     * Constant names are normally written in uppercase.
     */
    private static final int PORT_NUMBER = 9003;


    /*
     * The main() method is the starting point of the program.
     *
     * General method syntax:
     *
     * accessModifier keyword returnType methodName(parameters)
     *
     * public static void main(String[] args)
     *
     * public:
     * Allows the Java Virtual Machine to access the method.
     *
     * static:
     * The method belongs to the class. Java does not need to
     * create a CalculatorServer object before running it.
     *
     * void:
     * The method does not return a value.
     *
     * main:
     * The name of Java's starting method.
     *
     * String[] args:
     * An array that stores command-line arguments.
     */
    public static void main(String[] args) {

        System.out.println("Starting the calculator server...");


        /*
         * Create a ServerSocket inside a try-with-resources
         * statement.
         *
         * General syntax:
         *
         * try (ResourceType resource = new ResourceType()) {
         *     // Use the resource
         * }
         *
         * A resource created inside the parentheses is closed
         * automatically when the try block finishes.
         */
        try (ServerSocket serverSocket =
                     new ServerSocket(PORT_NUMBER)) {

            /*
             * ServerSocket constructor syntax:
             *
             * new ServerSocket(portNumber)
             *
             * PORT_NUMBER contains 9003, so the server listens
             * for client connections on port 9003.
             */
            System.out.println(
                    "Server is listening on port "
                            + PORT_NUMBER + "."
            );

            System.out.println(
                    "Waiting for a client to connect..."
            );


            /*
             * accept() waits for a client connection.
             *
             * Method syntax:
             *
             * Socket clientSocket = serverSocket.accept();
             *
             * accept() is a blocking method.
             *
             * This means that the program pauses on this line
             * until a client connects.
             *
             * When a client connects, accept() returns a Socket
             * representing the connection to that client.
             */
            try (Socket clientSocket = serverSocket.accept()) {

                System.out.println("A client has connected.");

                /*
                 * getInetAddress() returns the network address
                 * of the connected client.
                 */
                System.out.println(
                        "Client address: "
                                + clientSocket.getInetAddress()
                );


                /*
                 * Create the server's input and output streams.
                 */
                try (
                        /*
                         * clientSocket.getInputStream()
                         *
                         * Returns the byte stream through which
                         * the server receives data from the client.
                         *
                         * InputStreamReader converts the bytes
                         * into characters.
                         *
                         * BufferedReader allows the server to
                         * read complete lines using readLine().
                         */
                        BufferedReader input =
                                new BufferedReader(
                                        new InputStreamReader(
                                                clientSocket.getInputStream()
                                        )
                                );


                        /*
                         * clientSocket.getOutputStream()
                         *
                         * Returns the stream through which the
                         * server sends data to the client.
                         *
                         * The value true enables automatic flushing.
                         *
                         * Automatic flushing ensures that a message
                         * sent using println() is transmitted
                         * immediately.
                         */
                        PrintWriter output =
                                new PrintWriter(
                                        clientSocket.getOutputStream(),
                                        true
                                )
                ) {

                    System.out.println(
                            "Waiting to receive two numbers..."
                    );


                    /*
                     * Read the first value sent by the client.
                     *
                     * readLine() returns the received value as
                     * a String.
                     *
                     * For example, if the client sends 10,
                     * readLine() returns the String "10".
                     */
                    String firstNumberText = input.readLine();


                    /*
                     * Read the second value sent by the client.
                     */
                    String secondNumberText = input.readLine();


                    /*
                     * Check whether both values were received.
                     *
                     * readLine() returns null if the client closes
                     * the connection before sending a value.
                     */
                    if (firstNumberText == null
                            || secondNumberText == null) {

                        /*
                         * Send an error response to the client.
                         */
                        output.println(
                                "ERROR: Both numbers are required."
                        );

                        System.out.println(
                                "The client did not send both numbers."
                        );

                    } else {

                        /*
                         * Display the received values.
                         *
                         * At this point, the values are still
                         * Strings and have not yet been converted
                         * into numbers.
                         */
                        System.out.println(
                                "First value received: "
                                        + firstNumberText
                        );

                        System.out.println(
                                "Second value received: "
                                        + secondNumberText
                        );


                        /*
                         * Use a nested try-catch statement to handle
                         * invalid numeric values.
                         */
                        try {

                            /*
                             * Remove surrounding spaces from the
                             * values by using trim().
                             *
                             * trim() method syntax:
                             *
                             * stringVariable.trim()
                             *
                             * Example:
                             *
                             * "   10.5   ".trim()
                             *
                             * becomes:
                             *
                             * "10.5"
                             */
                            firstNumberText =
                                    firstNumberText.trim();

                            secondNumberText =
                                    secondNumberText.trim();


                            /*
                             * Convert the first String to a double.
                             *
                             * Method syntax:
                             *
                             * Double.parseDouble(stringValue)
                             *
                             * parseDouble() is a static method of
                             * the Double class.
                             *
                             * It converts numeric text into a
                             * double value.
                             *
                             * Example:
                             *
                             * Double.parseDouble("20.5")
                             *
                             * returns:
                             *
                             * 20.5
                             */
                            double firstNumber =
                                    Double.parseDouble(
                                            firstNumberText
                                    );


                            /*
                             * Convert the second String to a double.
                             */
                            double secondNumber =
                                    Double.parseDouble(
                                            secondNumberText
                                    );


                            /*
                             * Add the two numbers.
                             *
                             * The + operator performs addition when
                             * it is used with numeric values.
                             */
                            double total =
                                    firstNumber + secondNumber;


                            /*
                             * Display the calculation on the server.
                             */
                            System.out.println(
                                    "Calculation performed: "
                                            + firstNumber
                                            + " + "
                                            + secondNumber
                                            + " = "
                                            + total
                            );


                            /*
                             * Send the calculated total to the client.
                             *
                             * println() converts the double into text
                             * before sending it through the socket.
                             */
                            output.println(total);

                            System.out.println(
                                    "The total was sent to the client."
                            );

                        } catch (NumberFormatException error) {

                            /*
                             * NumberFormatException occurs when text
                             * cannot be converted into a number.
                             *
                             * Examples of invalid numeric input:
                             *
                             * abc
                             * ten
                             * 12A
                             * An empty String
                             */
                            output.println(
                                    "ERROR: Please enter valid numbers."
                            );

                            System.out.println(
                                    "The client sent an invalid number."
                            );

                            System.out.println(
                                    "Error message: "
                                            + error.getMessage()
                            );
                        }
                    }
                }

                /*
                 * The BufferedReader and PrintWriter are
                 * automatically closed here.
                 */
            }

            /*
             * The client Socket is automatically closed here.
             */
            System.out.println(
                    "The client connection has been closed."
            );

        } catch (IOException error) {

            /*
             * IOException handles networking and input/output
             * errors.
             *
             * Examples include:
             *
             * - Port 9003 is already in use.
             * - The ServerSocket cannot be created.
             * - The client disconnects unexpectedly.
             * - Data cannot be received or sent.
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
             * printStackTrace() displays detailed information
             * about the error for debugging.
             */
            error.printStackTrace();
        }

        /*
         * The ServerSocket is automatically closed here.
         */
        System.out.println("The calculator server has stopped.");
    }
}