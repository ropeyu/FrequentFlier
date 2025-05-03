<%--
  Retrieves details for a specific redemption event (award description, points, date, center name)
  based on award ID and passenger ID. Assumes one row per combo based on original query structure.
  Input Parameters: awardid, pid
  Output Format (Success): a_description#points_required#redemption_date#center_name#
  Output Format (None Found): None#No redemption found for Award ID: [awardid] and Passenger ID: [pid]#
  Output Format (Error): Error#[Error Message]#
--%>
<%@ page contentType="text/plain;charset=UTF-8" language="java" %>
<%@ page import="java.sql.*, java.text.SimpleDateFormat, javax.naming.Context, javax.naming.InitialContext, javax.naming.NamingException" %>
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
    // Simple date formatter
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
%>
<%
String awardId = request.getParameter("awardid");
String pid = request.getParameter("pid");
StringBuilder result = new StringBuilder();

if (awardId == null || awardId.trim().isEmpty() || pid == null || pid.trim().isEmpty()) {
    result.append("Error#Parameters (awardid, pid) required#");
    out.print(result.toString());
    return;
}

Connection con = null;
PreparedStatement ps = null;
ResultSet rs = null;

try {
    con = getDbConnection();

    // Ensure Redemption_history, Awards, ExchgCenters tables exist with specified cols and FKs
    String sql = "SELECT a.a_description, a.points_required, r.redemption_date, ec.center_name " +
                 "FROM Redemption_history r " +
                 "JOIN Awards a ON r.award_id = a.award_id " +
                 "JOIN ExchgCenters ec ON r.center_id = ec.center_id " +
                 "WHERE r.award_id = ? AND r.passid = ?";

    ps = con.prepareStatement(sql);
    ps.setString(1, awardId.trim());
    ps.setString(2, pid.trim());
    rs = ps.executeQuery();

    if (rs.next()) {
        // Append details with '#' delimiter
        result.append(rs.getString("a_description")).append("#");
        result.append(rs.getInt("points_required")).append("#");
        // Format date consistently (e.g., YYYY-MM-DD) or output N/A if null
        Date redemptionDate = rs.getDate("redemption_date");
        result.append(redemptionDate != null ? DATE_FORMAT.format(redemptionDate) : "N/A").append("#");
        result.append(rs.getString("center_name")).append("#");
        // If multiple rows were possible for same awardid/pid, this would need a loop.
    } else {
        result.append("None#No redemption found for Award ID: ").append(awardId.trim())
              .append(" and Passenger ID: ").append(pid.trim()).append("#");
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