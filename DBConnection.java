package visitormanagement;

import java.sql.*;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/visitor_management";
    private static final String USER = "root";  // change if needed
    private static final String PASS = "vmh646@mysql";      // your MySQL password

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
