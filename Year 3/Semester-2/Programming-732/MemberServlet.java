import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class MemberServlet extends HttpServlet {
    
    // Hard-coded credentials from the exam prompt
    private static final String VALID_USER = "coach";
    private static final String VALID_PASS = "fitzone2026";
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter(); 
        
        // 1: Read all five form parameters.
        String memberName = request.getParameter("memberName");
        String user = request.getParameter("user");
        String email = request.getParameter("email");
        String pass = request.getParameter("pass");
        String plan = request.getParameter("plan");

        // 2: Validate all fields with StringBuilder.
        StringBuilder errors = new StringBuilder();
        if (memberName == null || memberName.trim().isEmpty()) errors.append("Name is required.<br>");
        if (user == null || user.trim().isEmpty()) errors.append("Username is required.<br>");
        if (email == null || !email.contains("@")) errors.append("Valid email with '@' is required.<br>");
        if (pass == null || pass.length() < 6) errors.append("Password must be at least 6 characters.<br>");
        if (plan == null || plan.trim().isEmpty()) errors.append("A membership plan must be selected.<br>");

        // 3: If errors, set attribute, forward, return.
        if (errors.length() > 0) {
            request.setAttribute("error", errors.toString());
            RequestDispatcher rd = request.getRequestDispatcher("join.jsp");
            rd.forward(request, response);
            return;
        }

        // 4: Compare credentials to hard-coded values.
        if (user.equals(VALID_USER) && pass.equals(VALID_PASS)) {
            
            // 5: Create session, store user details.
            HttpSession session = request.getSession(); 
            session.setAttribute("user", user);
            session.setAttribute("memberName", memberName);
            session.setAttribute("email", email);
            session.setAttribute("plan", plan);
            session.setMaxInactiveInterval(1200); 
            
            // 6: Display welcome page, email and plan.
            out.println("<html><body>");
            out.println("<h2>Welcome to Fitzone, " + memberName + "!</h2>");
            out.println("<p>Your registered email: " + email + "</p>");
            out.println("<p>Your selected plan: " + plan + "</p>");
            out.println("</body></html>");
            out.close();
            
        } else {
            // 7: Forward invalid-credentials error.
            request.setAttribute("error", "Invalid username or password.");
            RequestDispatcher rd = request.getRequestDispatcher("join.jsp");
            rd.forward(request, response);
        }
    }
}