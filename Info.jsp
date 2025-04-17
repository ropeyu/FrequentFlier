<%-- File: C:\...\webapps\frequentflier\Info.jsp --%>
<%@ page import="java.sql.*" %>
<%@ page import="jakarta.servlet.jsp.JspWriter" %> <%-- Good practice for imports --%>
<%@ page contentType="text/plain" %> <%-- Set content type for plain text output --%>
<%!
    // Database connection details (Declare as member variables for the generated servlet)
    // !!! REPLACE THESE WITH YOUR ACTUAL ORACLE DETAILS !!!
    String dbURL = "jdbc:oracle:thin:@//artemis.vsnet.gmu.edu:1521/vse18c.vsnet.gmu.edu"; // From Login.java
    String dbUser = "skhamid"; // CHANGE
    String dbPassword = "tocekree"; // CHANGE
    String dbDriver = "oracle.jdbc.driver.OracleDriver"; // From Login.java
%>
<%
    // Get parameter from URL (?pid=...)
    String pidStr = request.getParameter("pid");
    int pid = -1; // Default invalid value
    String output = ""; // To store the result or error message

    // Validate the input parameter
    if (pidStr != null && !pidStr.trim().isEmpty()) {
        try {
            pid = Integer.parseInt(pidStr);
        } catch (NumberFormatException nfe) {
            output = "Error: Invalid pid format.";
            // pid remains -1
        }
    } else {
        output = "Error: Missing pid parameter.";
        // pid remains -1
    }

    Connection conn = null;
    PreparedStatement pstmt = null;
    ResultSet rs = null;

    // Proceed only if pid is valid
    if (pid != -1 && output.isEmpty()) {
        try {
            // 1. Load the Oracle JDBC driver
            Class.forName(dbDriver);

            // 2. Establish the connection
            conn = DriverManager.getConnection(dbURL, dbUser, dbPassword);

            // 3. Prepare the SQL statement (Adjust schema if needed)
            String sql = "SELECT p.pname, pa.total_points " +
                         "FROM Passengers p JOIN Point_Accounts pa ON p.passid = pa.passid " +
                         "WHERE p.passid = ?";
            pstmt = conn.prepareStatement(sql);

            // 4. Set the parameter safely
            pstmt.setInt(1, pid);

            // 5. Execute the query
            rs = pstmt.executeQuery();

            // 6. Process the result
            if (rs.next()) {
                // Format: name,points
                String pname = rs.getString("pname");
                int points = rs.getInt("total_points");
                output = pname + "," + points;
            } else {
                output = "No data found for pid: " + pid; // Passenger or points account not found
            }

        } catch (ClassNotFoundException e) {
            output = "Error: JDBC Driver not found. (" + e.getMessage() + ")";
            // Print stack trace to Tomcat logs for debugging server issues
        } catch (SQLException e) {
            output = "Error: Database connection or query failed. (" + e.getMessage() + ")";
        } catch (Exception e) {
            output = "Error: An unexpected error occurred. (" + e.getMessage() + ")";
        } finally {
            // 7. Close resources in reverse order of creation
            try { if (rs != null) rs.close(); } catch (SQLException e) { e.getMessage(); }
            try { if (pstmt != null) pstmt.close(); } catch (SQLException e) { e.getMessage(); }
            try { if (conn != null) conn.close(); } catch (SQLException e) { e.getMessage(); }
        }
    } // End if pid is valid

    // 8. Print the output directly to the response
    // JspWriter 'out' is implicitly available in JSPs
    out.print(output);
%>