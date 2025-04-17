<%-- File: C:\...\webapps\frequentflier\Flights.jsp --%>
<%@ page import="java.sql.*" %>
<%@ page import="jakarta.servlet.jsp.JspWriter" %> <%-- Or javax.servlet.jsp.JspWriter if using Tomcat 9 or older --%>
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
    StringBuilder outputBuilder = new StringBuilder(); // Use StringBuilder for efficiency with multiple rows

    // Validate the input parameter
    if (pidStr != null && !pidStr.trim().isEmpty()) {
        try {
            pid = Integer.parseInt(pidStr);
        } catch (NumberFormatException nfe) {
            outputBuilder.append("Error: Invalid pid format.");
            // pid remains -1
        }
    } else {
        outputBuilder.append("Error: Missing pid parameter.");
        // pid remains -1
    }

    Connection conn = null;
    PreparedStatement pstmt = null;
    ResultSet rs = null;

    // Proceed only if pid is valid and no previous error message set
    if (pid != -1 && outputBuilder.length() == 0) {
        try {
            // 1. Load the Oracle JDBC driver
            Class.forName(dbDriver);

            // 2. Establish the connection
            conn = DriverManager.getConnection(dbURL, dbUser, dbPassword);

            // 3. Prepare the SQL statement (Select flight info for the given passenger)
            // Using flight_miles based on your schema description
            String sql = "SELECT flight_id, flight_miles, destination FROM Flights WHERE passid = ?";
            pstmt = conn.prepareStatement(sql);

            // 4. Set the parameter safely
            pstmt.setInt(1, pid);

            // 5. Execute the query
            rs = pstmt.executeQuery();

            // 6. Process the results (potentially multiple rows)
            boolean firstRow = true;
            while (rs.next()) {
                if (!firstRow) {
                    outputBuilder.append("#"); // Use '#' as the row separator before the second row onwards
                }

                // Append columns separated by ','
                outputBuilder.append(rs.getString("flight_id")); // Get flight_id
                outputBuilder.append(",");
                outputBuilder.append(rs.getInt("flight_miles")); // Get flight_miles
                outputBuilder.append(",");
                outputBuilder.append(rs.getString("destination")); // Get destination

                firstRow = false; // Mark that we've processed at least one row
            }

            // If the loop never ran (no flights found), firstRow will still be true
            if (firstRow) {
                 outputBuilder.append("No flights found for pid: ").append(pid);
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
            // 7. Close resources in reverse order of creation
            try { if (rs != null) rs.close(); } catch (SQLException e) { e.getMessage(); }
            try { if (pstmt != null) pstmt.close(); } catch (SQLException e) { e.getMessage(); }
            try { if (conn != null) conn.close(); } catch (SQLException e) { e.getMessage(); }
        }
    } // End if pid is valid

    // 8. Print the final output (either data or error message)
    // JspWriter 'out' is implicitly available in JSPs
    out.print(outputBuilder.toString());
%>
