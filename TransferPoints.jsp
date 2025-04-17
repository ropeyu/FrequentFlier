<%-- File: C:\...\webapps\frequentflier\TransferPoints.jsp --%>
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
    // Get parameters from URL (?spid=...&dpid=...&npoints=...)
    String spidStr = request.getParameter("spid");
    String dpidStr = request.getParameter("dpid");
    String npointsStr = request.getParameter("npoints");

    int spid = -1, dpid = -1, npoints = -1;
    String output = "Transfer Failed: Invalid parameters provided."; // Default failure message

    // --- Parameter Validation ---
    try {
        // Check for missing parameters first
        if (spidStr == null || spidStr.trim().isEmpty() ||
            dpidStr == null || dpidStr.trim().isEmpty() ||
            npointsStr == null || npointsStr.trim().isEmpty()) {
             throw new IllegalArgumentException("Missing required parameters (spid, dpid, npoints).");
        }

        // Parse parameters
        spid = Integer.parseInt(spidStr);
        dpid = Integer.parseInt(dpidStr);
        npoints = Integer.parseInt(npointsStr);

        // Validate values
        if (spid <= 0 || dpid <= 0) {
            throw new IllegalArgumentException("Source and destination passenger IDs must be positive.");
        }
        if (spid == dpid) {
             throw new IllegalArgumentException("Source and destination passenger IDs cannot be the same.");
        }
        if (npoints <= 0) {
             throw new IllegalArgumentException("Number of points to transfer must be greater than zero.");
        }

        // If all validation passes, clear the default error message
        output = "";

    } catch (NumberFormatException nfe) {
        output = "Transfer Failed: Invalid number format for IDs or points.";
        // Ensure invalid numeric parameters are reset if needed (already handled by default values)
    } catch (IllegalArgumentException iae) {
        // Specific validation error message set within the catch block
        output = "Transfer Failed: " + iae.getMessage();
    }
    // --- End Parameter Validation ---


    Connection conn = null;
    PreparedStatement pstmtDeduct = null;
    PreparedStatement pstmtAdd = null;
    PreparedStatement checkStmt = null; // For checking account existence / points
    ResultSet checkRs = null;

    // Proceed only if parameters are valid (output string is still empty)
    if (output.isEmpty()) {
        try {
            // 1. Load the Oracle JDBC driver
            Class.forName(dbDriver);
            // 2. Establish the connection
            conn = DriverManager.getConnection(dbURL, dbUser, dbPassword);

            // *** Start Transaction ***
            conn.setAutoCommit(false);

            boolean success = false; // Flag to track overall success
            try {
                // --- Step 1: Attempt to Deduct points from source ---
                String sqlDeduct = "UPDATE Point_Accounts SET total_points = total_points - ? WHERE passid = ? AND total_points >= ?";
                pstmtDeduct = conn.prepareStatement(sqlDeduct);
                pstmtDeduct.setInt(1, npoints); // Amount to deduct
                pstmtDeduct.setInt(2, spid);    // Source passenger ID
                pstmtDeduct.setInt(3, npoints); // Check against this amount
                int rowsAffectedDeduct = pstmtDeduct.executeUpdate();

                if (rowsAffectedDeduct > 0) {
                    // Source update was successful (passenger found and had enough points)

                    // --- Step 2: Attempt to Add points to destination ---
                    String sqlAdd = "UPDATE Point_Accounts SET total_points = total_points + ? WHERE passid = ?";
                    pstmtAdd = conn.prepareStatement(sqlAdd);
                    pstmtAdd.setInt(1, npoints); // Amount to add
                    pstmtAdd.setInt(2, dpid);    // Destination passenger ID
                    int rowsAffectedAdd = pstmtAdd.executeUpdate();

                    if (rowsAffectedAdd > 0) {
                        // Destination update was successful (passenger found)
                        // *** Commit Transaction *** Both updates succeeded.
                        conn.commit();
                        success = true;
                        output = "Transfer Successful"; // Final success message
                    } else {
                        // Destination passenger account not found. ROLLBACK.
                        output = "Transfer Failed: Destination passenger point account not found.";
                        conn.rollback(); // Undo the deduction from Step 1
                    }
                } else {
                    // Source update failed. Check *why* (not found OR insufficient points). ROLLBACK.
                    // We need an extra query to differentiate the cause.
                    String checkSql = "SELECT total_points FROM Point_Accounts WHERE passid = ?";
                    checkStmt = conn.prepareStatement(checkSql);
                    checkStmt.setInt(1, spid);
                    checkRs = checkStmt.executeQuery();

                    if (checkRs.next()) {
                        // Source account exists, so failure must be due to insufficient points
                        output = "Transfer Failed: Insufficient points in source account.";
                    } else {
                        // Source account does not exist
                        output = "Transfer Failed: Source passenger point account not found.";
                    }
                    conn.rollback(); // Rollback (though nothing committed yet)
                }

            } catch (SQLException sqle) {
                // *** Rollback on any SQL error during the transaction steps ***
                 output = "Transfer Failed: Database error occurred during transaction.";
                if (conn != null) {
                    try {
                        conn.rollback();
                        output += " Transaction rolled back."; // Add detail
                    } catch (SQLException sqlEx) {
                         // Log the rollback error, but keep the primary failure message
                         output += " Error during rollback: " + sqlEx.getMessage();
                         sqlEx.out.print("Error: " + e.getMessage()); // Only print error message, not stack trace. // Log rollback error details
                    }
                }
                 sqle.out.print("Error: " + e.getMessage()); // Only print error message, not stack trace. // Log original SQL error
                // Optionally re-throw if needed, but setting output might be enough for this JSP
            } finally {
                 // --- IMPORTANT: Close statements used within the transaction block ---
                 // Use separate try-catch for each close inside this inner finally
                 try { if (checkRs != null) checkRs.close(); } catch (SQLException e) { e.getMessage(); }
                 try { if (checkStmt != null) checkStmt.close(); } catch (SQLException e) { e.getMessage(); }
                 try { if (pstmtDeduct != null) pstmtDeduct.close(); } catch (SQLException e) { e.getMessage(); }
                 try { if (pstmtAdd != null) pstmtAdd.close(); } catch (SQLException e) { e.getMessage(); }
            } // End inner try-catch-finally for transaction logic


        } catch (ClassNotFoundException e) {
             output = "Transfer Failed: JDBC Driver not found. (" + e.getMessage() + ")";
        } catch (SQLException e) {
             // Catch connection errors or errors setting autocommit
             if(output.isEmpty()) { // Avoid overwriting specific failure messages
                 output = "Transfer Failed: Database connection or setup error - " + e.getMessage();
             }
        } catch (Exception e) {
             // Catch any other unexpected errors
             if(output.isEmpty()) {
                 output = "Transfer Failed: An unexpected error occurred - " + e.getMessage();
             }
        } finally {
            // --- Ensure AutoCommit is reset and Connection is closed in the outer finally ---
            if (conn != null) {
                try {
                    // Reset autocommit only if connection wasn't closed due to a major error
                    if (!conn.isClosed()) {
                         conn.setAutoCommit(true);
                    }
                } catch (SQLException e) {
                    e.getMessage();
                }
                try {
                    conn.close(); // Close the connection
                } catch (SQLException e) {
                    e.getMessage();
                }
            }
        }
    } // End outer parameter validation 'if' block

    // 8. Print the final output message (Success or specific Failure reason)
    out.print(output);
%>
