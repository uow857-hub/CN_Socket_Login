package com.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class TestDB {
    public static void main(String[] args) {
        // 你的配置信息
        String url = "jdbc:mysql://localhost:3306/chat_system?useSSL=false&serverTimezone=UTC";
        String user = "root";
        String password = "123456"; // 你截图里设置的密码

        System.out.println("正在尝试连接数据库...");

        try {
            // 1. 加载驱动 (如果不确定版本，可以两个都试试，通常新版用 cj)
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                System.out.println("驱动加载成功 (com.mysql.cj.jdbc.Driver)");
            } catch (ClassNotFoundException e) {
                Class.forName("com.mysql.jdbc.Driver");
                System.out.println("驱动加载成功 (com.mysql.jdbc.Driver)");
            }

            // 2. 建立连接
            Connection conn = DriverManager.getConnection(url, user, password);

            if (conn != null) {
                System.out.println("=============================");
                System.out.println("✅ 恭喜！数据库连接成功！");
                System.out.println("=============================");
                conn.close();
            }

        } catch (SQLException e) {
            System.out.println("=============================");
            System.out.println("❌ 连接失败！请检查密码或数据库名。");
            System.out.println("错误信息: " + e.getMessage());
            System.out.println("=============================");
        } catch (ClassNotFoundException e) {
            System.out.println("❌ 找不到数据库驱动 jar 包！请检查 Libraries。");
            e.printStackTrace();
        }
    }
}