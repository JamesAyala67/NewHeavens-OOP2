package com.example.demo3;

import java.sql.Connection;

public class TestConnection {
    public static void main(String[] args) {
        Connection conn = DBConnection.getConnection();

        if (conn != null) {
            System.out.println(" Database connected");
        } else {
            System.out.println(" Database NOT connected");
        }
    }
}