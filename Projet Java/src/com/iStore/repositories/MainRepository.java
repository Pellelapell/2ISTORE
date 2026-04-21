package com.iStore.repositories;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MainRepository {

    public final static String URL = "jdbc:mysql://localhost:3306/iStore";
    public final static String DB_USER = "root";
    public final static String DB_PASSWD = "root1234";

    public static Connection createConnection() {
        Connection connection = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, DB_USER, DB_PASSWD);
        } catch (SQLException e) {
            System.out.println("ERROR SQL: unable to connect to the database");
        } catch (ClassNotFoundException e) {
            System.out.println("ERROR DRIVER");
        }
        return connection;
    }
}
