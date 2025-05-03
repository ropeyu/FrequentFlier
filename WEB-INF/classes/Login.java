// Source file: Login.java (compile this to Login.class)
import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;

@WebServlet("/login") // Maps this Servlet to the URL /frequentflier/login
public class Login extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain"); // Set content type early
        PrintWriter out = response.getWriter();

        // Get parameters from the URL
        String user = request.getParameter("user");
        String pass = request.getParameter("pass");
        String output = "No#"; // Default response, delimiter added

        // Basic Input Validation
        if (user == null || user.trim().isEmpty() || pass == null || pass.trim().isEmpty()) {
             out.write("Error#Missing user or password parameters#");
             return;
        }

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            // --- Get Database Details from JNDI ---
            Context initContext = new InitialContext();
            Context envContext = (Context) initContext.lookup("java:comp/env");
            String dbURL = (String) envContext.lookup("db.url");
            String dbUser = (String) envContext.lookup("db.user");
            String dbPassword = (String) envContext.lookup("db.password");
            String dbDriver = (String) envContext.lookup("db.driver");

            // 1. Load the JDBC driver
            Class.forName(dbDriver);

            // 2. Establish the connection
            conn = DriverManager.getConnection(dbURL, dbUser, dbPassword);

            // 3. Prepare the SQL statement (Use your actual table/column names)
            // Ensure 'Login' table exists with 'username', 'passwd', 'passid' columns
            String sql = "SELECT passid FROM Login WHERE username = ? AND passwd = ?";
            pstmt = conn.prepareStatement(sql);

            // 4. Set the parameters safely
            pstmt.setString(1, user.trim());
            pstmt.setString(2, pass); // Passwords might have significant whitespace

            // 5. Execute the query
            rs = pstmt.executeQuery();

            // 6. Process the result
            if (rs.next()) {
                // Login successful, get passenger id
                int pid = rs.getInt("passid"); // Use the correct column name
                output = "Yes#" + pid + "#"; // Use # delimiter
            } // Else: output remains "No#"

        } catch (NamingException e) {
            output = "Error#Configuration error: Cannot find JNDI environment entries. Check META-INF/context.xml. (" + e.getMessage() + ")#";
            log("JNDI NamingException in Login Servlet: " + e.getMessage(), e); // Log full stack trace to server logs
        } catch (ClassNotFoundException e) {
            output = "Error#Configuration error: JDBC Driver not found (" + e.getMessage() + ")#";
            log("JDBC Driver ClassNotFoundException in Login Servlet: " + e.getMessage(), e);
        } catch (SQLException e) {
            output = "Error#Database error: Connection or query failed. Check credentials and table/column names. (" + e.getMessage() + ")#";
            log("SQLException in Login Servlet: " + e.getMessage(), e);
        } catch (Exception e) {
            output = "Error#Unexpected server error. (" + e.getMessage() + ")#";
            log("Generic Exception in Login Servlet: " + e.getMessage(), e);
        } finally {
            // 7. Close resources in reverse order of creation
            try { if (rs != null) rs.close(); } catch (SQLException e) { log("Error closing ResultSet", e); }
            try { if (pstmt != null) pstmt.close(); } catch (SQLException e) { log("Error closing PreparedStatement", e); }
            try { if (conn != null) conn.close(); } catch (SQLException e) { log("Error closing Connection", e); }
        }

        // 8. Send the response back to the client
        out.write(output);
    }

    // Optional: Handle POST requests the same way for simplicity
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}