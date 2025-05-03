<%--
  Transfers points from a source passenger (spid) to a destination passenger (dpid).
  Performs checks for valid input, sufficient points, and updates within a transaction.
  Input Parameters: spid, dpid, npoints
  Output Format (Success): Success#Point transfer successful. [npoints] points transferred from [spid] to [dpid]#
  Output Format (Error): Error#[Specific Error Message]#
--%>
<%@ page contentType="text/plain;charset=UTF-8" language="java" %>
<%@ page import="java.sql.*, javax.naming.Context, javax.naming.InitialContext, javax.naming.NamingException" %>
<%!
    // Helper function to get database connection using JNDI
    private Connection getDbConnection() throws NamingException, SQLException, ClassNotFoundException {
        Context initContext = new InitialContext();
        Context envContext = (Context) initContext.lookup("java:comp/env");
        String dbURL = (String) envContext.lookup("db.url");
        String dbUser = (String) envContext.lookup("db.user");
        String dbPassword = (String) envContext.lookup("db.password");
        String dbDriver = (String) envContext.lookup("db.driver");
        Class.forName(dbDriver);
        return DriverManager.getConnection(dbURL, dbUser, dbPassword);
    }
%>
<%
String spid = request.getParameter("spid");
String dpid = request.getParameter("dpid");
String npointsStr = request.getParameter("npoints");
StringBuilder result = new StringBuilder();

// --- Input Validation ---
if (spid == null || dpid == null || npointsStr == null ||
    spid.trim().isEmpty() || dpid.trim().isEmpty() || npointsStr.trim().isEmpty()) {
    result.append("Error#Parameters (spid, dpid, npoints) required#");
    out.print(result.toString());
    return;
}

String sourcePid = spid.trim();
String destPid = dpid.trim();

if (sourcePid.equals(destPid)) {
    result.append("Error#Cannot transfer points to the same account#");
    out.print(result.toString());
    return;
}

int npoints = 0;
try {
    npoints = Integer.parseInt(npointsStr.trim());
    if (npoints <= 0) {
        result.append("Error#Number of points must be positive#");
        out.print(result.toString());
        return;
    }
} catch (NumberFormatException e) {
    result.append("Error#Invalid number format for points#");
    out.print(result.toString());
    return;
}

// --- Database Transaction ---
Connection con = null;
PreparedStatement checkStmt = null;
PreparedStatement deductStmt = null;
PreparedStatement addStmt = null;
ResultSet checkRs = null;
boolean transactionActive = false;

try {
    con = getDbConnection();
    con.setAutoCommit(false); // Start transaction
    transactionActive = true;

    // 1. Check if source passenger exists and has enough points
    // Ensure Point_Accounts table exists with passid, total_points columns
    String checkSql = "SELECT total_points FROM Point_Accounts WHERE passid = ?";
    checkStmt = con.prepareStatement(checkSql);
    checkStmt.setString(1, sourcePid);
    checkRs = checkStmt.executeQuery();

    if (checkRs.next()) {
        int currentPoints = checkRs.getInt("total_points");
        if (currentPoints < npoints) {
            // No need to rollback yet, just set error and return
            result.append("Error#Insufficient points. Available: ").append(currentPoints).append(", Required: ").append(npoints).append("#");
            // Close resources carefully before returning
            try { if (checkRs != null) checkRs.close(); } catch (SQLException e) {}
            try { if (checkStmt != null) checkStmt.close(); } catch (SQLException e) {}
            if (transactionActive) try { con.rollback(); } catch (SQLException ex) {} // Rollback cleanly
            try { if (con != null) con.close(); } catch (SQLException e) {}
            out.print(result.toString());
            return;
        }
    } else {
        result.append("Error#Source passenger ID (").append(sourcePid).append(") not found in Point Accounts#");
        // Close resources carefully before returning
        try { if (checkRs != null) checkRs.close(); } catch (SQLException e) {}
        try { if (checkStmt != null) checkStmt.close(); } catch (SQLException e) {}
        if (transactionActive) try { con.rollback(); } catch (SQLException ex) {} // Rollback cleanly
        try { if (con != null) con.close(); } catch (SQLException e) {}
        out.print(result.toString());
        return;
    }
    // Close check resources
    try { checkRs.close(); } catch (SQLException e) {}
    try { checkStmt.close(); } catch (SQLException e) {}
    checkRs = null;
    checkStmt = null;


    // 2. Deduct points from source
    String deductSql = "UPDATE Point_Accounts SET total_points = total_points - ? WHERE passid = ?";
    deductStmt = con.prepareStatement(deductSql);
    deductStmt.setInt(1, npoints);
    deductStmt.setString(2, sourcePid);
    int rows1 = deductStmt.executeUpdate();

    // 3. Add points to destination
    String addSql = "UPDATE Point_Accounts SET total_points = total_points + ? WHERE passid = ?";
    addStmt = con.prepareStatement(addSql);
    addStmt.setInt(1, npoints);
    addStmt.setString(2, destPid);
    int rows2 = addStmt.executeUpdate();

    // 4. Commit or Rollback based on update results
    if (rows1 > 0 && rows2 > 0) {
        con.commit();
        transactionActive = false; // Transaction finished
        result.append("Success#Point transfer successful. ").append(npoints)
              .append(" points transferred from ").append(sourcePid)
              .append(" to ").append(destPid).append("#");
    } else {
        con.rollback(); // Rollback if either update failed
        transactionActive = false;
        if (rows1 <= 0) {
             result.append("Error#Transfer failed. Could not deduct points from source ID: ").append(sourcePid).append(". Check if ID is valid.#");
        } else { // rows2 must be <= 0 if we got here
             result.append("Error#Transfer failed. Could not add points to destination ID: ").append(destPid).append(". Check if ID is valid Point Account.#");
        }
    }

} catch (NamingException e) {
    result = new StringBuilder("Error#Server configuration error: ").append(e.getMessage()).append("#");
    if (transactionActive) try { con.rollback(); } catch (SQLException ex) {} // Rollback on error
} catch (ClassNotFoundException e) {
    result = new StringBuilder("Error#Database driver configuration error: ").append(e.getMessage()).append("#");
    if (transactionActive) try { con.rollback(); } catch (SQLException ex) {}
} catch (SQLException e) {
    result = new StringBuilder("Error#Database error during transfer: ").append(e.getMessage()).append("#");
    if (transactionActive) try { con.rollback(); } catch (SQLException ex) {} // Rollback on SQL error
} catch (Exception e) {
    result = new StringBuilder("Error#An unexpected error occurred during transfer: ").append(e.getMessage()).append("#");
    if (transactionActive) try { con.rollback(); } catch (SQLException ex) {} // Rollback on other errors
} finally {
    // Close all resources including the check statement/resultset if they weren't already
    try { if (checkRs != null && !checkRs.isClosed()) checkRs.close(); } catch (SQLException e) {}
    try { if (checkStmt != null && !checkStmt.isClosed()) checkStmt.close(); } catch (SQLException e) {}
    try { if (deductStmt != null) deductStmt.close(); } catch (SQLException e) {}
    try { if (addStmt != null) addStmt.close(); } catch (SQLException e) {}
    // Rollback if transaction is still marked active (implies an error happened before commit/rollback)
    if (transactionActive) {
        try {
            if (con != null) con.rollback();
        } catch (SQLException ex) {
            // Log rollback failure if necessary
        }
    }
    try { if (con != null) con.close(); } catch (SQLException e) {}
    // Print final result
    out.print(result.toString());
}
%>