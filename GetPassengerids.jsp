<%-- File: C:\...\webapps\frequentflier\GetPassengerids.jsp --%>
<%@ page import="java.sql.*" %>
<%@ page import="jakarta.servlet.jsp.JspWriter" %> <%-- Use jakarta for Tomcat 10+ --%>
<%@ page contentType="text/plain" %> <%-- Set content type for plain text output --%>
<%!
    // Database connection details (Declare as member variables for the generated servlet)
    // !!! REPLACE THESE WITH YOUR ACTUAL ORACLE DETAILS !!!
        String dbURL = "jdbc:oracle:thin:@//artemis.vsnet.gmu.edu:1521/vse18c.vsnet.gmu.edu"; // CHANGE
        String dbUser = "username"; // CHANGE
        String dbPassword = "password"; // CHANGE
        String dbDriver = "oracle.jdbc.driver.OracleDriver"; // Usually correct
%>
<%
    // Get parameter from URL (?pid=...) - This is the CURRENT passenger ID to exclude
    String currentPidStr = request.getParameter("pid");
    int currentPid = -1; // Default invalid value
    StringBuilder outputBuilder = new StringBuilder(); // Use StringBuilder for efficiency

    // --- Parameter Validation ---
    if (currentPidStr == null || currentPidStr.trim().isEmpty()) {
        outputBuilder.append("Error: Missing current pid parameter.");
    } else {
        try {
            currentPid = Integer.parseInt(currentPidStr);
            if (currentPid <= 0) { // Optional: Ensure pid is positive
                 outputBuilder.append("Error: Invalid current pid value.");
                 currentPid = -1; // Reset to invalid state
            }
        } catch (NumberFormatException nfe) {
            outputBuilder.append("Error: Invalid current pid format. Must be a number.");
            // currentPid remains -1
        }
    }
    // --- End Parameter Validation ---

    Connection conn = null;
    PreparedStatement pstmt = null;
    ResultSet rs = null;

    // Proceed only if currentPid is valid (validation passed)
    if (currentPid != -1 && outputBuilder.length() == 0) { // Check if no error message was set
        try {
            // 1. Load the Oracle JDBC driver
            Class.forName(dbDriver);

            // 2. Establish the connection
            conn = DriverManager.getConnection(dbURL, dbUser, dbPassword);

            // 3. Prepare the SQL statement (Get all passenger IDs from Passengers table except the current one)
            String sql = "SELECT passid FROM Passengers WHERE passid != ? ORDER BY passid";
            pstmt = conn.prepareStatement(sql);

            // 4. Set the parameter safely (the ID to exclude)
            pstmt.setInt(1, currentPid);

            // 5. Execute the query
            rs = pstmt.executeQuery();

            // 6. Process the results (potentially multiple passenger IDs)
            boolean firstRow = true;
            while (rs.next()) {
                if (!firstRow) {
                    outputBuilder.append("#"); // Use '#' as the row separator
                }
                // Append the passenger id found
                outputBuilder.append(rs.getInt("passid"));
                firstRow = false; // Mark that we've processed at least one row
            }

            // If the loop never ran (e.g., only one passenger exists in total, or the current pid was the only one)
            if (firstRow) {
                 outputBuilder.append("No other passenger IDs found."); // Or empty string might be acceptable too
            }

        } catch (ClassNotFoundException e) {
            outputBuilder.setLength(0); // Clear partial results
            outputBuilder.append("Error: JDBC Driver not found. (").append(e.getMessage()).append(")");
        } catch (SQLException e) {
            outputBuilder.setLength(0); // Clear partial results
            outputBuilder.append("Error: Database connection or query failed. (").append(e.getMessage()).append(")");
        } catch (Exception e) {
            outputBuilder.setLength(0); // Clear partial results
            outputBuilder.append("Error: An unexpected error occurred. (").append(e.getMessage()).append(")");
        } finally {
            // 7. Close resources in reverse order of creation, checking for nulls
            try { if (rs != null) rs.close(); } catch (SQLException e) { e.getMessage(); }
            try { if (pstmt != null) pstmt.close(); } catch (SQLException e) { e.getMessage(); }
            try { if (conn != null) conn.close(); } catch (SQLException e) { e.getMessage(); }
        }
    } // End if currentPid is valid

    // 8. Print the final output string (data or error message)
    out.print(outputBuilder.toString());
%>
