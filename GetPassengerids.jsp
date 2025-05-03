<%--
  Retrieves all passenger IDs except the one provided.
  Input Parameter: pid (the ID to exclude)
  Output Format (Success): passid1#passid2#...#
  Output Format (None Found): None#No other passengers found#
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
        Class.forName(dbDriver);
        return DriverManager.getConnection(dbURL, dbUser, dbPassword);
    }
%>
<%
String pid = request.getParameter("pid");
StringBuilder result = new StringBuilder();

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

    // Ensure Passengers table exists with passid column
    String sql = "SELECT passid FROM Passengers WHERE passid != ?";
    ps = con.prepareStatement(sql);
    ps.setString(1, pid.trim());
    rs = ps.executeQuery();

    boolean found = false;
    while (rs.next()) {
        found = true;
        result.append(rs.getString("passid")).append("#"); // Append value and delimiter
    }

    if (!found) {
        result.append("None#No other passengers found#");
    }

} catch (NamingException e) {
    result = new StringBuilder("Error#Server configuration error: ").append(e.getMessage()).append("#");
} catch (ClassNotFoundException e) {
    result = new StringBuilder("Error#Database driver configuration error: ").append(e.getMessage()).append("#");
} catch (SQLException e) {
    result = new StringBuilder("Error#Database query failed: ").append(e.getMessage()).append("#");
} catch (Exception e) {
    result = new StringBuilder("Error#An unexpected error occurred: ").append(e.getMessage()).append("#");
} finally {
    try { if (rs != null) rs.close(); } catch (SQLException e) {}
    try { if (ps != null) ps.close(); } catch (SQLException e) {}
    try { if (con != null) con.close(); } catch (SQLException e) {}
    out.print(result.toString());
}
%>