<%-- test url: http://localhost:8080/frequentflier/Flights.jsp?pid=5 --%>

<%@ page import="java.sql.*" %>
<%
    // response.setContentType("text/plain");

    String pid = request.getParameter("pid");

    if (pid == null || pid.trim().isEmpty()) {
        out.println("Error: Parameters (pid) required.");
    } else {
        try {
            DriverManager.registerDriver(new oracle.jdbc.OracleDriver());
            String url = "jdbc:oracle:thin:@artemis.vsnet.gmu.edu:1521/vse18c.vsnet.gmu.edu";
            Connection con = DriverManager.getConnection(url, "username", "password"); // Replace with actual username and password

            String sql = "SELECT f.flight_id, f.flight_miles, f.destination " +
                         "FROM flights f " +
                         "WHERE f.passid = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, pid);
            ResultSet rs = ps.executeQuery();

            String result = "";
            boolean found = false;
            while (rs.next()) {
                found = true;
                result += rs.getString("flight_id")  + ", ";
                result += rs.getInt("flight_miles")  + ", ";
                result += rs.getString("destination") + "<br>";
            }

            if (!found) {
                result += "No flight found for ID: " + pid + "<br>";
            }

            rs.close();
            ps.close();
            con.close();
            out.println(result);
        } catch (Exception e) {
            out.println("Error: " + e.getMessage());
        }
    }
%>