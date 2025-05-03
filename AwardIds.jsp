<%--
  Retrieves distinct award IDs for a given passenger ID.
  Input Parameter: pid (passenger ID)
  Output Format (Success): awardId1#awardId2#...#
  Output Format (None Found): None#No award IDs found for ID: [pid]#
  Output Format (Error): Error#[Error Message]#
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
        Class.forName(dbDriver); // Load driver
        return DriverManager.getConnection(dbURL, dbUser, dbPassword);
    }
%>
<%
String pid = request.getParameter("pid");
StringBuilder result = new StringBuilder(); // Use StringBuilder for efficiency

if (pid == null || pid.trim().isEmpty()) {
    result.append("Error#Parameter (pid) required#");
    out.print(result.toString());
    return;
}

Connection con = null;
PreparedStatement ps = null;
ResultSet rs = null;

try {
    con = getDbConnection();

    // Ensure Redemption_History table exists with award_id and passid columns
    String sql = "SELECT DISTINCT award_id FROM Redemption_History WHERE passid = ?";
    ps = con.prepareStatement(sql);
    ps.setString(1, pid.trim());
    rs = ps.executeQuery();

    boolean found = false;
    while (rs.next()) {
        found = true;
        result.append(rs.getString("award_id")).append("#"); // Append value and delimiter
    }

    if (!found) {
        // Send a specific indicator for no results
        result.append("None#No award IDs found for ID: ").append(pid.trim()).append("#");
    }

} catch (NamingException e) {
    result = new StringBuilder("Error#Server configuration error retrieving DB connection details: ").append(e.getMessage()).append("#");
    // Consider logging the full exception server-side for debugging
    // application.log("JNDI NamingException in AwardIds.jsp: " + e.getMessage(), e);
} catch (ClassNotFoundException e) {
    result = new StringBuilder("Error#Database driver configuration error: ").append(e.getMessage()).append("#");
    // application.log("ClassNotFoundException in AwardIds.jsp: " + e.getMessage(), e);
} catch (SQLException e) {
    result = new StringBuilder("Error#Database query failed: ").append(e.getMessage()).append("#");
    // application.log("SQLException in AwardIds.jsp: " + e.getMessage(), e);
} catch (Exception e) {
    result = new StringBuilder("Error#An unexpected error occurred: ").append(e.getMessage()).append("#");
    // application.log("Exception in AwardIds.jsp: " + e.getMessage(), e);
} finally {
    // Close resources cleanly
    try { if (rs != null) rs.close(); } catch (SQLException e) { /* Log or ignore */ }
    try { if (ps != null) ps.close(); } catch (SQLException e) { /* Log or ignore */ }
    try { if (con != null) con.close(); } catch (SQLException e) { /* Log or ignore */ }
    // Print the final result string
    out.print(result.toString());
}
%>