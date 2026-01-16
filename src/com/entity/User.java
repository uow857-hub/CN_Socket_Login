package com.entity;

/**
 * 用户实体类，对应数据库 users 表
 */
public class User {
    private int id;              // 用户唯一ID
    private String username;     // 用户名
    private String password;     // 密码

    // 无参构造函数（JDBC反射使用）
    public User() {}

    // 带参构造函数（业务开发使用）
    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Getter 和 Setter 方法
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}