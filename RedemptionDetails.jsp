<%-- test url: http://localhost:8080/frequentflier/RedemptionDetails.jsp?awardid=6&pid=24 --%>

<%@ page import="java.sql.*" %>
<%
String awardId = request.getParameter("awardid");
String pid = request.getParameter("pid");

if (awardId == null || awardId.trim().isEmpty() || pid == null || pid.trim().isEmpty()) {
    out.println("Error: Parameters (awardid, pid) required.");;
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

    String sql = "SELECT a.a_description, a.points_required, r.redemption_date, ec.center_name " +
                 "FROM Redemption_history r " +
                 "JOIN Awards a ON r.award_id = a.award_id " +
                 "JOIN ExchgCenters ec ON r.center_id = ec.center_id " +
                 "WHERE r.award_id = ? AND r.passid = ?";

    ps = con.prepareStatement(sql);
    ps.setString(1, awardId);
    ps.setString(2, pid);
    rs = ps.executeQuery();

    if (rs.next()) {
        result += rs.getString("a_description") + ", ";
        result += rs.getInt("points_required") + ", ";
        result += rs.getDate("redemption_date") + ", ";
        result += rs.getString("center_name") + "<br>";
    } else {
        result += "No redemption found for ID: " + awardId + " and Passenger ID: " + pid + "<br>";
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
