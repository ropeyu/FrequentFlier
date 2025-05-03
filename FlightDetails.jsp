<%--
  Retrieves flight details (departure, arrival, miles) and associated trip details (id, miles) for a given flight ID.
  Input Parameter: flightid
  Output Format (Success with Trips): dept_datetime#arrival_datetime#flight_miles#trip1_id#trip1_miles#trip2_id#trip2_miles#...#
  Output Format (Success no Trips): dept_datetime#arrival_datetime#flight_miles#NoTrips#
  Output Format (Flight Not Found): None#No flight found for ID: [flightid]#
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
String flightId = request.getParameter("flightid");
StringBuilder result = new StringBuilder();

if (flightId == null || flightId.trim().isEmpty()) {
    result.append("Error#Parameter (flightid) required#");
    out.print(result.toString());
    return;
}

Connection con = null;
PreparedStatement flightStmt = null;
PreparedStatement tripStmt = null;
ResultSet flightRs = null;
ResultSet tripRs = null;

try {
    con = getDbConnection();

    // Ensure Flights table exists with specified columns and flight_id PK/Unique
    String flightQuery = "SELECT dept_datetime, arrival_datetime, flight_miles FROM Flights WHERE flight_id = ?";
    flightStmt = con.prepareStatement(flightQuery);
    flightStmt.setString(1, flightId.trim());
    flightRs = flightStmt.executeQuery();

    if (flightRs.next()) {
        // Append flight details with '#' delimiter
        Timestamp deptTs = flightRs.getTimestamp("dept_datetime");
        Timestamp arrTs = flightRs.getTimestamp("arrival_datetime");
        result.append(deptTs != null ? deptTs.toString() : "N/A").append("#");
        result.append(arrTs != null ? arrTs.toString() : "N/A").append("#");
        result.append(flightRs.getInt("flight_miles")).append("#");
    } else {
        result.append("None#No flight found for ID: ").append(flightId.trim()).append("#");
        // Close resources early and return if flight not found
        try { if (flightRs != null) flightRs.close(); } catch (SQLException e) {}
        try { if (flightStmt != null) flightStmt.close(); } catch (SQLException e) {}
        try { if (con != null) con.close(); } catch (SQLException e) {}
        out.print(result.toString());
        return; // Exit early
    }
    // Close flight resources after use
    try { if (flightRs != null) flightRs.close(); } catch (SQLException e) {}
    try { if (flightStmt != null) flightStmt.close(); } catch (SQLException e) {}
    flightRs = null; // Mark as closed
    flightStmt = null;

    // Fetch associated trips
    // Ensure Trips, Flights_Trips tables exist with specified columns and FK relationships
    String tripQuery = "SELECT t.trip_id, t.trip_miles " +
                       "FROM Trips t " +
                       "JOIN Flights_Trips ft ON t.trip_id = ft.trip_id " +
                       "WHERE ft.flight_id = ?";
    tripStmt = con.prepareStatement(tripQuery);
    tripStmt.setString(1, flightId.trim());
    tripRs = tripStmt.executeQuery();

    boolean foundTrips = false;
    while (tripRs.next()) {
        foundTrips = true;
        // Append trip details with '#' delimiter
        result.append(tripRs.getString("trip_id")).append("#").append(tripRs.getInt("trip_miles")).append("#");
    }

    if (!foundTrips) {
        result.append("NoTrips#"); // Indicate no trips found, appended to flight details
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
    // Close remaining resources
    try { if (tripRs != null) tripRs.close(); } catch (SQLException e) {}
    try { if (tripStmt != null) tripStmt.close(); } catch (SQLException e) {}
    // Ensure flight resources closed if an exception happened before explicit close
    try { if (flightRs != null && !flightRs.isClosed()) flightRs.close(); } catch (SQLException e) {}
    try { if (flightStmt != null && !flightStmt.isClosed()) flightStmt.close(); } catch (SQLException e) {}
    try { if (con != null) con.close(); } catch (SQLException e) {}
    out.print(result.toString());
}
%>