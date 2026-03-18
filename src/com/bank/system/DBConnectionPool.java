package com.bank.system;

import java.sql.*;
import java.util.*;

public class DBConnectionPool {

    private static final String URL = "jdbc:oracle:thin:@orcl:1521/orcl";
    private static final String USER = "g342";
    private static final String PASSWORD = "g342";

    private static final int POOL_SIZE = 5;
    private static List<Connection> pool = new ArrayList<>();

    static {
        try {
            for (int i = 0; i < POOL_SIZE; i++) {
                pool.add(DriverManager.getConnection(URL, USER, PASSWORD));
            }
            System.out.println("Connection Pool Initialized");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static synchronized Connection getConnection() throws SQLException {
        if (!pool.isEmpty()) {
            return pool.remove(0);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static synchronized void releaseConnection(Connection con) {
        if (con != null) pool.add(con);
    }
}