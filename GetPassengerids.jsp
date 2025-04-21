<%-- test url: http://localhost:8080/frequentflier/GetPassengerids.jsp?pid=1 --%>

<%@ page import="java.sql.*" %>
<%
String pid = request.getParameter("pid");

if (pid == null || pid.trim().isEmpty()) {
    out.println("Error: Parameters (pid) required.");
    return;
}

Connection con = null;
PreparedStatement ps = null;
ResultSet rs = null;
String result = "";

try {
    DriverManager.registerDriver(new oracle.jdbc.OracleDriver());
    String url = "jdbc:oracle:thin:@artemis.vsnet.gmu.edu:1521/vse18c.vsnet.gmu.edu";
    con = DriverManager.getConnection(url, "username", "password"); // Replace with actual username and password

    String sql = "SELECT passid FROM Passengers WHERE passid != ?";
    ps = con.prepareStatement(sql);
    ps.setString(1, pid);
    rs = ps.executeQuery();

    boolean found = false;
    while (rs.next()) {
        found = true;
        result += rs.getString("passid") + "<br>";
    }

    if (!found) {
        result += "No other passengers found for ID: " + pid + "<br>";
    }
    
} catch (Exception e) {
    out.println("Error: " + e.getMessage());
} finally {
    if (rs != null) try { rs.close(); } catch (SQLException e) {}
    if (ps != null) try { ps.close(); } catch (SQLException e) {}
    if (con != null) try { con.close(); } catch (SQLException e) {}
    out.println(result);
}
%>