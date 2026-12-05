// 1: read all parameter
String memberName = request.getParameter("memberName");
String userName = request.getParameter("userName");
String email = request.getParameter("email");
String password = request.getParameter("password");
String plan = request.getParameter("plan");

// 2: validate all fields
StringBuilder error = new StringBuilder();
if (memberName == null || memberName.trim().isEmpty()) errors.append("Name is required!<br>");
if (userName == null || userName.trim().isEmpty()) errors.append("Username is required!<br>");
if (email == null || !email.contains("@")) errors.append("Email is not valid format<br>");
if (password == null || password.trim().length() < 6) errors.append("Password must be atleast 6 characters long!<br>");
if (plan == null || plan.trim().isEmpty()) errors.append("Please select a plan!<br>");

// 3: If errors, set attribute, forward, return.
if (errors.length() > 0) {
	request.setAttribute("error", errors.toString());
	
}

// 4: Compare credentials to hard-coded values.


	// 5: Create session, store user details.


	// 6: Display welcome page, email and plan.


	// 7: Forward invalid-credentials error.