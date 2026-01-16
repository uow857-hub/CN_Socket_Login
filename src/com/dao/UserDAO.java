package com.dao;

// 添加这些导入语句来解决“找不到符号”的问题
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
// 如果你还用到了其他 SQL 类，可以直接用下面这一行代替上面所有
// import java.sql.*;

import com.entity.User; // 确保导入了你的实体类
public class UserDAO {
    // 登录验证
    public boolean login(String username, String password) {
        // 1. 打印前端传过来的值，确认没有乱码或空格
        System.out.println("==== UserDAO 登录验证开始 ====");
        System.out.println("收到用户名: [" + username + "]");
        System.out.println("收到密码: [" + password + "]");

        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                boolean exists = rs.next(); // 判断是否有匹配行

                // 2. 打印数据库查询结果
                if (exists) {
                    System.out.println("✅ 数据库结果: 匹配成功！");
                } else {
                    System.out.println("❌ 数据库结果: 账号或密码不匹配。");
                }

                return exists;
            }
        } catch (SQLException e) {
            System.out.println("⚠️ 数据库查询出错: " + e.getMessage());
            e.printStackTrace();
        } finally {
            System.out.println("==== UserDAO 验证结束 ====");
        }
        return false;
    }

    // 注册用户
    public boolean register(String username, String password) {
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}