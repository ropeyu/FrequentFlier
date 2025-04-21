<%-- test url: http://localhost:8080/frequentflier/TransferPoints.jsp?spid=24&dpid=1&npoints=5 --%>

<%@ page import="java.sql.*" %>
<%
String spid = request.getParameter("spid");
String dpid = request.getParameter("dpid");
String npointsStr = request.getParameter("npoints");

if (spid == null || dpid == null || npointsStr == null ||
    spid.trim().isEmpty() || dpid.trim().isEmpty() || npointsStr.trim().isEmpty()) {
        out.println("Error: Parameters (spid, dpid, npoints) required.");
    return;
}

int npoints = 0;
try {
    npoints = Integer.parseInt(npointsStr);
    if (npoints <= 0) {
        out.println("Error: Number of points must be positive.");
        return;
    }
} catch (NumberFormatException e) {
    out.println("Error: Invalid number format for points.");
    return;
}

Connection con = null;
PreparedStatement deductStmt = null;
PreparedStatement addStmt = null;
String result = "";

try {
    DriverManager.registerDriver(new oracle.jdbc.OracleDriver());
    String url = "jdbc:oracle:thin:@artemis.vsnet.gmu.edu:1521/vse18c.vsnet.gmu.edu";
    con = DriverManager.getConnection(url, "username", "password"); // Replace with actual username and password
    con.setAutoCommit(false);

    String deductSql = "UPDATE Point_Accounts SET total_points = total_points - ? WHERE passid = ?";
    deductStmt = con.prepareStatement(deductSql);
    deductStmt.setInt(1, npoints);
    deductStmt.setString(2, spid);
    int rows1 = deductStmt.executeUpdate();

    String addSql = "UPDATE Point_Accounts SET total_points = total_points + ? WHERE passid = ?";
    addStmt = con.prepareStatement(addSql);
    addStmt.setInt(1, npoints);
    addStmt.setString(2, dpid);
    int rows2 = addStmt.executeUpdate();

    if (rows1 > 0 && rows2 > 0) {
        con.commit();
        result += "Point transfer successful. " + npoints + " points transferred from passenger ID " + spid + " to passenger ID " + dpid + ".<br>";
    } else {
        con.rollback();
        result += "Error: Transfer failed. Please check if both passenger IDs are valid.<br>";
    }

} catch (Exception e) {
    if (con != null) try { con.rollback(); } catch (SQLException ex) {}
    out.println("Error: " + e.getMessage());
} finally {
    if (deductStmt != null) try { deductStmt.close(); } catch (SQLException e) {}
    if (addStmt != null) try { addStmt.close(); } catch (SQLException e) {}
    if (con != null) try { con.close(); } catch (SQLException e) {}
    out.println(result);
}
%>