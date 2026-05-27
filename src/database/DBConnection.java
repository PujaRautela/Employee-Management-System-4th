package database;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/ems";
    private static final String USER = "root";
    private static final String PASSWORD = "PUJA@rautela2006";

    private static Connection con;

    public static Connection getConnection() {

        try {
            if (con != null && !con.isClosed()) {
                return con;
            }

            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(URL, USER, PASSWORD);
            return con;

        } catch (Exception e) {
            throw new IllegalStateException("Unable to connect to the employee management database.", e);
        }
    }
}