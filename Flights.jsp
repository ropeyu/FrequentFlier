<%--
  Retrieves flight ID, miles, and destination for flights associated with a given passenger ID.
  Input Parameter: pid
  Output Format (Success): flight1_id#flight1_miles#flight1_dest#flight2_id#flight2_miles#flight2_dest#...#
  Output Format (None Found): None#No flights found for ID: [pid]#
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

    // Ensure 'flights' table exists with 'flight_id', 'flight_miles', 'destination', and 'passid' columns.
    // Verify if 'passid' is the correct column linking flights to passengers.
    String sql = "SELECT f.flight_id, f.flight_miles, f.destination " +
                 "FROM flights f " +
                 "WHERE f.passid = ?";
    ps = con.prepareStatement(sql);
    ps.setString(1, pid.trim());
    rs = ps.executeQuery();

    boolean found = false;
    while (rs.next()) {
        found = true;
        result.append(rs.getString("flight_id")).append("#");
        result.append(rs.getInt("flight_miles")).append("#");
        result.append(rs.getString("destination")).append("#");
    }

    if (!found) {
        result.append("None#No flights found for ID: ").append(pid.trim()).append("#");
    }

} catch (NamingException e) {
    result = new StringBuilder("Error#Server configuration error: ").append(e.getMessage()).append("#");
} catch (ClassNotFoundException e) {
    result = new StringBuilder("Error#Database driver configuration error: ").append(e.getMessage()).append("#");
} catch (SQLException e) {
    result = new StringBuilder("Error#Database query failed (check table/column 'flights.passid'?): ").append(e.getMessage()).append("#");
    // application.log("SQL Error in Flights.jsp for pid=" + pid.trim() + ": " + e.getMessage(), e);
} catch (Exception e) {
    result = new StringBuilder("Error#An unexpected error occurred: ").append(e.getMessage()).append("#");
} finally {
    try { if (rs != null) rs.close(); } catch (SQLException e) {}
    try { if (ps != null) ps.close(); } catch (SQLException e) {}
    try { if (con != null) con.close(); } catch (SQLException e) {}
    out.print(result.toString());
}
%>