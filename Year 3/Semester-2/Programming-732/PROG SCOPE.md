SECTION A — THEORY (20 MARKS)
QUESTION 1 — Swing Layout Managers (5 marks)
A clinic is developing a Java Swing application. The interface contains a patient search bar, a patient information form, action buttons and a status message.

A junior developer places all the components directly into a single JFrame.

1.1 Explain why using several nested JPanel containers, each with its own layout manager, is a better design than placing all components directly into the frame.

Provide at least four reasons. (5 marks)

QUESTION 2 — JDBC Statement Types (5 marks)
A company is developing a Java application that communicates with a MySQL database.

2.1 Explain the differences between the following JDBC interfaces:
* Statement
* PreparedStatement
* CallableStatement
Provide a suitable SQL or Java example for each, and identify when each should be used. (5 marks)

QUESTION 3 — HTTP GET and POST (10 marks)
A university is developing a web application using Java Servlets. The application allows students to search courses, log in, update personal information and view their timetables.

3.1 Explain the purpose of HTTP and critically compare the GET and POST methods.

Your answer must address:

a) The fundamental differences between GET and POST, including how data is transmitted. (2 marks)

b) The security implications of each method, including the visibility of sensitive information. (2 marks)

c) The performance implications of GET and POST. (2 marks)

d) The meaning of idempotency and how it applies to GET and POST. (2 marks)

e) Recommend the appropriate HTTP method for searching courses, logging in, updating student details and viewing a shareable timetable. Justify your recommendations. (2 marks)                                                                                                  

SECTION B - JAVA NETWORKING (30 MARKS)
QUESTION 4 - Client and Server Chat Application (30 marks)

A company requires a simple Java client-server chat application. The server listens for a single client and
continuously reads incoming messages. The client uses a Java Swing interface. TCP port 6000 is used;
the client connects to localhost. A conversation ends when the client types "bye". Complete TODOs 1-17.
Question 4.1 - Server-side program: ChatServer.java
import java.io.*;
import java.net.*;
public class ChatServer {
public static void main(String[] args) {
final int PORT = 6000;
// TODO 1: Create ServerSocket inside try-with-resources.
try (______________________________) {
System.out.println("Server started.");
// TODO 2: Accept a single client in try-with-resources.
try (______________________________) {
BufferedReader in = new BufferedReader(
new InputStreamReader(clientSocket.getInputStream()));
PrintWriter out = new PrintWriter(
clientSocket.getOutputStream(), true);
String message;
// TODO 3: Keep reading messages until connection ends.
while (______________________________) {
// TODO 4: Check "bye" (ignore case), reply and break.
if (______________________________) {
out.println("bye");
____________________;
}
// TODO 5: Print received message on server console.
______________________________;
out.println("Server received: " + message);
}
}
} catch (IOException e) {
System.out.println(e.getMessage());
}
}
}

Question 4.2 - Client-side Swing program: ChatClient.java
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;
public class ChatClient extends JFrame {
private JTextArea chatArea;
private JTextField inputField;
private JButton sendButton;
private Socket socket;
private BufferedReader in;
private PrintWriter out;
public ChatClient() {
setTitle("Chat Client");
setSize(500, 400);
setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
setLayout(new BorderLayout());
// TODO 6: Create non-editable JTextArea.
chatArea = ____________________;
______________________________;
add(new JScrollPane(chatArea), BorderLayout.CENTER);
JPanel bottomPanel = new JPanel(new BorderLayout());
// TODO 7: JTextField and JButton("Send").
inputField = ____________________;
sendButton = ____________________;
// TODO 8: Input at CENTER and button at EAST.
______________________________;
______________________________;
// TODO 9: Add panel SOUTH of frame.
______________________________;
sendButton.addActionListener(e -> sendMessage());
inputField.addActionListener(e -> sendMessage());
setVisible(true);
connectToServer();
}
private void connectToServer() {
try {
// TODO 10: Connect to localhost on port 6000.
socket = new ____________________;
in = new BufferedReader(new InputStreamReader(
socket.getInputStream()));
out = new PrintWriter(socket.getOutputStream(), true);
chatArea.append("Connected to server.\n");
} catch (IOException e) {
chatArea.append("Connection failed: "
+ e.getMessage() + "\n");
}
}
private void sendMessage() {
// TODO 11: Return if output stream is null.
if (____________________) {
return;
}
// TODO 12: Get message from input field.
String message = ____________________;
// TODO 13: Return if message is empty.
if (____________________) {
return;
}
// TODO 14: Send, append to chatArea, clear input.
______________________________;
______________________________;
______________________________;
try {
// TODO 15: Read server response.
String response = ____________________;
// TODO 16: If null, show disconnected;
// otherwise display response.
if (____________________) {
chatArea.append("Server disconnected.\n");
} else {
______________________________;
}
// TODO 17: If "bye", append ending message,
// close out, in, socket, and disable controls.
if (message.equalsIgnoreCase("bye")) {
______________________________;
______________________________;
______________________________;
______________________________;
______________________________;
______________________________;
}
} catch (IOException e) {
chatArea.append("Error: " + e.getMessage() + "\n");
}
}
public static void main(String[] args) {
SwingUtilities.invokeLater(ChatClient::new);
}
}

SECTION C - DATABASES AND SERVLETS (50 MARKS)
QUESTION 5 - JDBC Student Management System (25 marks)
A university uses a MySQL database named school_db with a Students table containing id (INT), name
(VARCHAR), course (VARCHAR) and mark (DOUBLE). Complete TODOs 1-11 to INSERT, SELECT, UPDATE
and DELETE records. Use PreparedStatement for INSERT, UPDATE and DELETE.
File: StudentCRUD.java
import java.sql.*;
public class StudentCRUD {
private static final String URL =
"jdbc:mysql://localhost:3306/school_db";
private static final String USER = "root";
private static final String PASSWORD = "";
// CREATE
public static void insertStudent(int id, String name,
String course, double mark) {
// TODO 1: INSERT with four placeholders.
String sql = "____________________________";
// TODO 2: Connection and PreparedStatement.
try (Connection conn = ____________________________;
PreparedStatement ps = ____________________________) {
// TODO 3: Bind four params and executeUpdate.
______________________________;
______________________________;
______________________________;
______________________________;
int rows = ____________________;
System.out.println("Rows inserted: " + rows);
} catch (SQLException e) {
System.out.println(e.getMessage());
}
}
// READ
public static void getAllStudents() {
// TODO 4: SELECT all student records.
String sql = "____________________________";
// TODO 5: Connection, Statement, ResultSet.
try (Connection conn = ____________________________;
Statement stmt = ____________________________;
ResultSet rs = ____________________________) {
// TODO 6: Loop and retrieve all four columns.
while (____________________) {
int id = ____________________;
String name = ____________________;
String course = ____________________;
double mark = ____________________;
System.out.println(id + " " + name + " "
+ course + " " + mark);
}
} catch (SQLException e) {
System.out.println(e.getMessage());
}
}
// UPDATE
public static void updateMark(int id, double newMark) {
// TODO 7: UPDATE with two placeholders,
// Connection and PreparedStatement.
String sql = "____________________________";
try (Connection conn = ____________________________;
PreparedStatement ps = ____________________________) {
// TODO 8: Bind double to 1 and id to 2.
______________________________;
______________________________;
// TODO 9: Execute update and store row count.
int rows = ____________________;
System.out.println("Rows updated: " + rows);
} catch (SQLException e) {
System.out.println(e.getMessage());
}
}
// DELETE
public static void deleteStudent(int id) {
// TODO 10: DELETE by id with one placeholder.
String sql = "____________________________";
try (Connection conn = DriverManager.getConnection(
URL, USER, PASSWORD);
PreparedStatement ps = conn.prepareStatement(sql)) {
ps.setInt(1, id);
// TODO 11: Execute and print deleted row count.
int rows = ____________________;
______________________________;
} catch (SQLException e) {
System.out.println(e.getMessage());
}
}
} 

QUESTION 6 - Java Servlet Registration and Login (25 marks)
A gym uses a Java Servlet to process a five-field membership form. Validate required fields, password
length of at least six characters, email containing @ and plan selection. Forward errors to join.jsp,
compare hard-coded login credentials, create a session and display a welcome page. Complete TODOs
1-7.
Provided form: join.jsp
<!DOCTYPE html>
Programming 732 | Mock Examination Paper Page 6
<html>
<head><title>Membership Registration</title></head>
<body>
<h2>Register as a Member</h2>
<form action="MemberServlet" method="post">
Full Name: <input type="text" name="memberName">
Username: <input type="text" name="user">
Email: <input type="email" name="email">
Password: <input type="password" name="pass">
Membership Plan:
<select name="plan">
<option value="">Select Plan</option>
<option value="Basic">Basic</option>
<option value="Premium">Premium</option>
<option value="Student">Student</option>
</select>
<input type="submit" value="Register">
</form>
</body>
</html>
File: MemberServlet.java
import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
public class MemberServlet extends HttpServlet {
private static final String VALID_USER = "coach";
private static final String VALID_PASS = "fitzone2026";
@Override
protected void doPost(HttpServletRequest request,
HttpServletResponse response)
throws ServletException, IOException {
response.setContentType("text/html;charset=UTF-8");
// TODO 1: Read all five form parameters.
String memberName = ____________________;
String user = ____________________;
String email = ____________________;
String pass = ____________________;
String plan = ____________________;
// TODO 2: Validate all fields with StringBuilder.
// Required: non-empty; password >= 6 chars;
// email contains '@'; plan selected.
StringBuilder errors = new StringBuilder();
______________________________;
______________________________;
______________________________;
______________________________;
______________________________;
______________________________;
// TODO 3: If errors, set attribute, forward, return.
if (____________________) {
request.setAttribute("error", errors.toString());
RequestDispatcher rd =
request.getRequestDispatcher("join.jsp");
______________________________;
______________________________;
}
// TODO 4: Compare credentials to hard-coded values.
if (______________________________) {
// TODO 5: Create session, store user details.
HttpSession session = ____________________;
Programming 732 | Mock Examination Paper Page 7
session.setAttribute("user", ____________________);
session.setAttribute("memberName", ____________________);
session.setAttribute("email", ____________________);
session.setAttribute("plan", ____________________);
session.setMaxInactiveInterval(1200);
// TODO 6: Display welcome page, email and plan.
PrintWriter out = response.getWriter();
out.println("<html><body>");
______________________________;
______________________________;
______________________________;
out.println("</body></html>");
out.close();
} else {
// TODO 7: Forward invalid-credentials error.
request.setAttribute("error",
"Invalid username or password.");
RequestDispatcher rd =
request.getRequestDispatcher(____________________);
rd.forward(____________________, ____________________);
}
}
}