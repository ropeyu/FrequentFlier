<%-- test url: http://localhost:8080/frequentflier/Info.jsp?pid=1 --%>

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
    String sql = "SELECT p.pname, pa.total_points " +
                 "FROM Passengers p JOIN Point_Accounts pa ON p.passid = pa.passid " +
                 "WHERE p.passid = ?";
    ps = con.prepareStatement(sql);
    ps.setString(1, pid);
    rs = ps.executeQuery();

    if (rs.next()) {
        result += rs.getString("pname") + ", ";
        result += rs.getInt("total_points") + "<br>";
    } else {
        result += "No passenger found with ID: " + pid  + "<br>";
    }

} catch (Exception e) {
    out.println("Error: " + e.getMessage());
} finally {
    if (rs != null) rs.close();
    if (ps != null) ps.close();
    if (con != null) con.close();
    out.println(result);
}
%>