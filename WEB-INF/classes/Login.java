import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;

@WebServlet("/login") // Maps this Servlet to the URL /frequentflier/login
public class Login extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // --- Oracle Database Connection Details ---
        // !!! REPLACE THESE WITH YOUR ACTUAL ORACLE DETAILS !!!
        String dbURL = "jdbc:oracle:thin:@//artemis.vsnet.gmu.edu:1521/vse18c.vsnet.gmu.edu"; // CHANGE
        String dbUser = "usernaame"; // CHANGE
        String dbPassword = "password"; // CHANGE
        String dbDriver = "oracle.jdbc.driver.OracleDriver"; // Usually correct

        // Get parameters from the URL (e.g., ?user=...&pass=...)
        String user = request.getParameter("user");
        String pass = request.getParameter("pass");

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        String output = "No"; // Default response

        try {
            // 1. Load the Oracle JDBC driver
            Class.forName(dbDriver);

            // 2. Establish the connection
            conn = DriverManager.getConnection(dbURL, dbUser, dbPassword);

            // 3. Prepare the SQL statement (Use your actual table/column names)
            // Using passwd as column name based on your schema
            String sql = "SELECT passid FROM Login WHERE username = ? AND passwd = ?";
            pstmt = conn.prepareStatement(sql);

            // 4. Set the parameters safely
            pstmt.setString(1, user);
            pstmt.setString(2, pass);

            // 5. Execute the query
            rs = pstmt.executeQuery();

            // 6. Process the result
            if (rs.next()) {
                // Login successful, get passenger id (passid based on your schema)
                int pid = rs.getInt("passid"); // Use the correct column name
                output = "Yes:" + pid;
            } // Else: output remains "No"

        } catch (ClassNotFoundException e) {
            output = "Error: JDBC Driver not found. (" + e.getMessage() + ")";
            e.printStackTrace(); // Print to Tomcat logs
        } catch (SQLException e) {
            output = "Error: Database connection or query failed. (" + e.getMessage() + ")";
            e.printStackTrace(); // Print to Tomcat logs
        } catch (Exception e) {
            output = "Error: An unexpected error occurred. (" + e.getMessage() + ")";
            e.printStackTrace(); // Print to Tomcat logs
        } finally {
            // 7. Close resources in reverse order of creation
            try { if (rs != null) rs.close(); } catch (SQLException e) { e.printStackTrace(); }
            try { if (pstmt != null) pstmt.close(); } catch (SQLException e) { e.printStackTrace(); }
            try { if (conn != null) conn.close(); } catch (SQLException e) { e.printStackTrace(); }
        }

        // 8. Send the response back to the client (browser or app)
        response.setContentType("text/plain"); // Set content type to plain text
        response.getWriter().write(output);    // Write the result string
    }

    // Optional: Handle POST requests the same way for simplicity
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
