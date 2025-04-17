<%-- File: C:\...\webapps\frequentflier\RedemptionDetails.jsp --%>
<%@ page import="java.sql.*" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="jakarta.servlet.jsp.JspWriter" %> <%-- Use jakarta for Tomcat 10+ --%>
<%@ page contentType="text/plain" %> <%-- Set content type for plain text output --%>
<%!
    // Database connection details (Declare as member variables for the generated servlet)
    // !!! REPLACE THESE WITH YOUR ACTUAL ORACLE DETAILS !!!
        String dbURL = "jdbc:oracle:thin:@//artemis.vsnet.gmu.edu:1521/vse18c.vsnet.gmu.edu"; // CHANGE
        String dbUser = "username"; // CHANGE
        String dbPassword = "password"; // CHANGE
        String dbDriver = "oracle.jdbc.driver.OracleDriver"; // Usually correct

    // Date formatter (adjust format string if needed, e.g., just "yyyy-MM-dd")
    SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd");
%>
<%
    // Get parameters from URL (?awardid=...&pid=...)
    String awardIdStr = request.getParameter("awardid");
    String pidStr = request.getParameter("pid");

    int pid = -1; // Default invalid value for passenger id
    long awardId = -1; // Default invalid value for award id (use long as it's NUMBER(38,0))
    StringBuilder outputBuilder = new StringBuilder(); // Use StringBuilder for efficient string building

    // --- Parameter Validation ---
    if (pidStr == null || pidStr.trim().isEmpty()) {
        outputBuilder.append("Error: Missing pid parameter.");
    } else {
        try {
            pid = Integer.parseInt(pidStr);
            if (pid <= 0) { // Optional: Check if pid should be positive
                 outputBuilder.append("Error: Invalid pid value.");
                 pid = -1;
            }
        } catch (NumberFormatException nfe) {
            outputBuilder.append("Error: Invalid pid format. Must be a number.");
            // pid remains -1
        }
    }

    if (awardIdStr == null || awardIdStr.trim().isEmpty()) {
         // Append error message, adding a space if a pid error already exists
         if (outputBuilder.length() > 0) outputBuilder.append(" ");
        outputBuilder.append("Error: Missing awardid parameter.");
    } else {
         try {
            // Assuming award_id is NUMBER type in the database
            awardId = Long.parseLong(awardIdStr);
             if (awardId <= 0) { // Optional: Check if awardId should be positive
                 if (outputBuilder.length() > 0) outputBuilder.append(" ");
                 outputBuilder.append("Error: Invalid awardid value.");
                 awardId = -1;
             }
        } catch (NumberFormatException nfe) {
             if (outputBuilder.length() > 0) outputBuilder.append(" ");
            outputBuilder.append("Error: Invalid awardid format. Must be a number.");
            // awardId remains -1
        }
    }
    // --- End Parameter Validation ---

    Connection conn = null;
    PreparedStatement pstmt = null;
    ResultSet rs = null;

    // Proceed only if both pid and awardId are valid (validation passed)
    if (pid != -1 && awardId != -1 && outputBuilder.length() == 0) { // Check if no error message was set
        try {
            // 1. Load the Oracle JDBC driver
            Class.forName(dbDriver);

            // 2. Establish the connection
            conn = DriverManager.getConnection(dbURL, dbUser, dbPassword);

            // 3. Prepare the SQL statement (Join Awards, Redemption_History, ExchgCenters)
            String sql = "SELECT aw.a_description, aw.points_required, rh.redemption_date, ec.center_name " +
                         "FROM Redemption_History rh " +
                         "JOIN Awards aw ON rh.award_id = aw.award_id " +
                         "JOIN ExchgCenters ec ON rh.center_id = ec.center_id " +
                         "WHERE rh.passid = ? AND rh.award_id = ? " +
                         "ORDER BY rh.redemption_date"; // Order results chronologically
            pstmt = conn.prepareStatement(sql);

            // 4. Set the parameters safely
            pstmt.setInt(1, pid);
            pstmt.setLong(2, awardId); // Use setLong for awardId

            // 5. Execute the query
            rs = pstmt.executeQuery();

            // 6. Process the results (could be multiple rows if same award redeemed multiple times)
            boolean firstRow = true;
            while (rs.next()) {
                if (!firstRow) {
                    outputBuilder.append("#"); // Use '#' as the row separator for multiple redemptions
                }
                // Retrieve data for the current redemption instance
                String description = rs.getString("a_description");
                int pointsRequired = rs.getInt("points_required");
                Date redemptionDate = rs.getDate("redemption_date"); // Get as java.sql.Date
                String centerName = rs.getString("center_name");

                // Append columns separated by ','
                outputBuilder.append(description != null ? description : "N/A"); // Handle potential nulls
                outputBuilder.append(",");
                outputBuilder.append(pointsRequired); // points_required likely NOT NULL
                outputBuilder.append(",");
                outputBuilder.append(redemptionDate != null ? sdfDate.format(redemptionDate) : "N/A");
                outputBuilder.append(",");
                outputBuilder.append(centerName != null ? centerName : "N/A"); // Handle potential nulls

                firstRow = false; // Mark that we've processed at least one row
            }

            // If the loop never ran (no redemptions found for this pair), firstRow will still be true
            if (firstRow) {
                 outputBuilder.append("No redemption details found for pid: ").append(pid).append(" and awardid: ").append(awardId);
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
    } // End if parameters are valid

    // 8. Print the final output string (data or error message)
    out.print(outputBuilder.toString());
%>
