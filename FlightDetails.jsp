<%-- File: C:\...\webapps\frequentflier\FlightDetails.jsp --%>
<%@ page import="java.sql.*" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="jakarta.servlet.jsp.JspWriter" %>
<%@ page contentType="text/plain" %>
<%!
    // Database connection details
    // !!! REPLACE THESE WITH YOUR ACTUAL ORACLE DETAILS !!!
        String dbURL = "jdbc:oracle:thin:@//artemis.vsnet.gmu.edu:1521/vse18c.vsnet.gmu.edu"; // CHANGE
        String dbUser = "username"; // CHANGE
        String dbPassword = "password"; // CHANGE
        String dbDriver = "oracle.jdbc.driver.OracleDriver"; // Usually correct

    // Date formatter (adjust format string if needed, e.g., "yyyy-MM-dd HH:mm" if seconds aren't needed)
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
%>
<%
    // Get parameter from URL (?flightid=...)
    String flightId = request.getParameter("flightid");
    StringBuilder outputBuilder = new StringBuilder();

    // --- Parameter Validation ---
    if (flightId == null || flightId.trim().isEmpty()) {
        outputBuilder.append("Error: Missing or empty flightid parameter.");
    }
    // --- End Parameter Validation ---

    Connection conn = null;
    PreparedStatement pstmtFlight = null;
    PreparedStatement pstmtTrip = null;
    ResultSet rsFlight = null;
    ResultSet rsTrip = null;

    // Proceed only if flightId is valid (parameter validation passed)
    if (outputBuilder.length() == 0) {
        try {
            // 1. Load the Oracle JDBC driver
            Class.forName(dbDriver);

            // 2. Establish the connection
            conn = DriverManager.getConnection(dbURL, dbUser, dbPassword);

            // --- Query 1: Get Flight Details ---
            String sqlFlight = "SELECT dept_datetime, arrival_datetime, flight_miles FROM Flights WHERE flight_id = ?";
            pstmtFlight = conn.prepareStatement(sqlFlight);
            pstmtFlight.setString(1, flightId);
            rsFlight = pstmtFlight.executeQuery();

            if (rsFlight.next()) {
                // Flight found, retrieve details
                Timestamp deptTs = rsFlight.getTimestamp("dept_datetime");
                Timestamp arrTs = rsFlight.getTimestamp("arrival_datetime");
                int flightMiles = rsFlight.getInt("flight_miles");

                // Append formatted flight details to output
                outputBuilder.append(deptTs != null ? sdf.format(deptTs) : "N/A");
                outputBuilder.append(",");
                outputBuilder.append(arrTs != null ? sdf.format(arrTs) : "N/A");
                outputBuilder.append(",");
                outputBuilder.append(flightMiles);

                // --- Query 2: Get Associated Trip Details ---
                String sqlTrip = "SELECT ft.trip_id, t.trip_miles " +
                                 "FROM Flights_Trips ft JOIN Trips t ON ft.trip_id = t.trip_id " +
                                 "WHERE ft.flight_id = ?";
                // Re-use the connection, create a new statement
                pstmtTrip = conn.prepareStatement(sqlTrip);
                pstmtTrip.setString(1, flightId); // Use the same flightId
                rsTrip = pstmtTrip.executeQuery();

                // Use a separate StringBuilder for trip info
                StringBuilder tripsInfo = new StringBuilder();
                boolean firstTrip = true;
                while (rsTrip.next()) {
                    if (!firstTrip) {
                        tripsInfo.append(";"); // Separator between trips
                    }
                    // Format: trip_id:trip_miles
                    tripsInfo.append(rsTrip.getString("trip_id"));
                    tripsInfo.append(":");
                    tripsInfo.append(rsTrip.getInt("trip_miles"));
                    firstTrip = false;
                }
                // --- End Trip Query Processing ---

                // Append the combined trip info string (will be empty if no trips found)
                outputBuilder.append(","); // Separator between flight details and trip details
                outputBuilder.append(tripsInfo.toString());

            } else {
                // Flight ID not found in the Flights table
                outputBuilder.append("No details found for flightid: ").append(flightId);
            }
             // --- End Flight Query Processing ---

        } catch (ClassNotFoundException e) {
            outputBuilder.setLength(0); // Clear any partial output on critical error
            outputBuilder.append("Error: JDBC Driver not found. (").append(e.getMessage()).append(")");
        } catch (SQLException e) {
            outputBuilder.setLength(0); // Clear partial output
            outputBuilder.append("Error: Database connection or query failed. (").append(e.getMessage()).append(")");
        } catch (Exception e) {
            outputBuilder.setLength(0); // Clear partial output
            outputBuilder.append("Error: An unexpected error occurred. (").append(e.getMessage()).append(")");
        } finally {
            // 7. Close ALL resources in reverse order of creation, checking for nulls
            try { if (rsTrip != null) rsTrip.close(); } catch (SQLException e) { e.getMessage(); }
            try { if (pstmtTrip != null) pstmtTrip.close(); } catch (SQLException e) { e.getMessage(); }
            try { if (rsFlight != null) rsFlight.close(); } catch (SQLException e) { e.getMessage(); }
            try { if (pstmtFlight != null) pstmtFlight.close(); } catch (SQLException e) { e.getMessage(); }
            try { if (conn != null) conn.close(); } catch (SQLException e) { e.getMessage(); }
        }
    } // End of parameter validation 'if' block

    // 8. Print the final output string (data or error message)
    out.print(outputBuilder.toString());
%>
