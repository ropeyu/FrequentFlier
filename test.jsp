<%@page import="java.sql.*"%>
<%

DriverManager.registerDriver(new oracle.jdbc.OracleDriver());
String url="jdbc:oracle:thin:@artemis.vsnet.gmu.edu:1521/vse18c.vsnet.gmu.edu";
Connection con = DriverManager.getConnection(url, "username", "password"); // Replace with actual username and password
Statement stmt=con.createStatement();
ResultSet rs=stmt.executeQuery("Select * from ExchgCenters");
String result="";
while(rs.next()){
result+=rs.getObject("center_name")+"<br>";
    }
con.close();
out.print(result);
%>
