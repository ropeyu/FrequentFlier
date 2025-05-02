<%-- test url: http://localhost:8080/frequentflier/FlightDetails.jsp?flightid=FL001 --%>

<%@ page import="java.sql.*" %>
<%-- This script retrieves flight and trip details based on a flight ID. 
     It connects to an Oracle database to fetch departure and arrival times, 
     flight miles, and associated trip information for the given flight ID. 
     If no flight or trips are found, it outputs an error message. 
     The database connection and resources are properly closed after execution. --%>
<%
String flightId = request.getParameter("flightid");
if (flightId == null || flightId.isEmpty()) {
    out.println("Error: Parameters (flightid) required.");
    return;
}

Connection con = null;
PreparedStatement flightStmt = null;
PreparedStatement tripStmt = null;
ResultSet flightRs = null;
ResultSet tripRs = null;
String result = "";

try {
    DriverManager.registerDriver(new oracle.jdbc.OracleDriver());
    String url = "jdbc:oracle:thin:@artemis.vsnet.gmu.edu:1521/vse18c.vsnet.gmu.edu";
    con = DriverManager.getConnection(url, "ryu2", "eejidrof"); // Database credentials

    String flightQuery = "SELECT dept_datetime, arrival_datetime, flight_miles FROM Flights WHERE flight_id = ?";
    flightStmt = con.prepareStatement(flightQuery);
    flightStmt.setString(1, flightId);
    flightRs = flightStmt.executeQuery();

    if (flightRs.next()) {
        result += flightRs.getTimestamp("dept_datetime") + ", ";
        result += flightRs.getTimestamp("arrival_datetime") + ", ";
        result += flightRs.getInt("flight_miles") + ", ";
    } else {
        result += "No flight found for ID: " + flightId;
        if (flightRs != null) flightRs.close();
        if (flightStmt != null) flightStmt.close();
        if (con != null) con.close();
        return;
    }

    String tripQuery = "SELECT t.trip_id, t.trip_miles " +
                       "FROM Trips t " +
                       "JOIN Flights_Trips ft ON t.trip_id = ft.trip_id " +
                       "WHERE ft.flight_id = ?";
    tripStmt = con.prepareStatement(tripQuery);
    tripStmt.setString(1, flightId);
    tripRs = tripStmt.executeQuery();

    boolean foundTrips = false;
    boolean firstTrip = true;
    while (tripRs.next()) {
        foundTrips = true;
        if (!firstTrip) {
            result += "# ";
        }
        result += tripRs.getString("trip_id") + ", " + tripRs.getInt("trip_miles");
        firstTrip = false;
    }

    if (!foundTrips) {
        result += "No trips found for ID: " + flightId;
    }
    else {
        result += "#";
    }

} catch (Exception e) {
    out.println("Error: " + e.getMessage());
} finally {
    // Close resources after all work is done
    if (tripRs != null) tripRs.close();
    if (tripStmt != null) tripStmt.close();
    if (flightRs != null) flightRs.close();
    if (flightStmt != null) flightStmt.close();
    if (con != null) con.close();
    out.println(result);
}
%>