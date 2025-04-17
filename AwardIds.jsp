<%-- File: C:\...\webapps\frequentflier\AwardIds.jsp --%>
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
    // Get parameter from URL (?pid=...)
    String pidStr = request.getParameter("pid");
    int pid = -1; // Default invalid value
    StringBuilder outputBuilder = new StringBuilder();

    // --- Parameter Validation ---
    if (pidStr == null || pidStr.trim().isEmpty()) {
        outputBuilder.append("Error: Missing pid parameter.");
    } else {
        try {
            pid = Integer.parseInt(pidStr);
            if (pid <= 0) {
                 outputBuilder.append("Error: Invalid pid value.");
                 pid = -1; // Reset pid to invalid state
            }
        } catch (NumberFormatException nfe) {
            outputBuilder.append("Error: Invalid pid format. Must be a number.");
            // pid remains -1
        }
    }
    // --- End Parameter Validation ---

    Connection conn = null;
    PreparedStatement pstmt = null;
    ResultSet rs = null;

    // Proceed only if pid is valid (validation passed and pid is not -1)
    if (pid != -1 && outputBuilder.length() == 0) { // Check if no error message was set during validation
        try {
            // 1. Load the Oracle JDBC driver
            Class.forName(dbDriver);

            // 2. Establish the connection
            conn = DriverManager.getConnection(dbURL, dbUser, dbPassword);

            // 3. Prepare the SQL statement (Get distinct award IDs for the passenger)
            String sql = "SELECT DISTINCT award_id FROM Redemption_History WHERE passid = ? ORDER BY award_id";
            pstmt = conn.prepareStatement(sql);

            // 4. Set the parameter safely
            pstmt.setInt(1, pid);

            // 5. Execute the query
            rs = pstmt.executeQuery();

            // 6. Process the results
            boolean firstRow = true;
            while (rs.next()) {
                if (!firstRow) {
                    outputBuilder.append("#"); // Use '#' as the row separator before the second ID onwards
                }
                // Append the award_id. 
                outputBuilder.append(rs.getInt("award_id"));
                firstRow = false; // Mark that we've processed at least one row
            }

            // If the loop never ran (no awards found for this passenger), firstRow will still be true
            if (firstRow) {
                 outputBuilder.append("No awards found for pid: ").append(pid);
            }

        } catch (ClassNotFoundException e) {
            outputBuilder.setLength(0); // Clear any partial results on critical error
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
    } // End if pid is valid and no validation error

    // 8. Print the final output string (data or error message)
    // JspWriter 'out' is implicitly available in JSPs
    out.print(outputBuilder.toString());
%>
