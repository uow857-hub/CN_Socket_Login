package com.servlet; // 对应你的项目路径

import com.dao.UserDAO;
import com.entity.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. 设置请求编码，防止中文乱码
        request.setCharacterEncoding("UTF-8");

        // 2. 获取表单数据
        String name = request.getParameter("username");
        String pass = request.getParameter("password");

        // 3. 封装成对象（利用你刚才创建的 Entity）
        User user = new User(name, pass);

        // 4. 调用 DAO 写入数据库
        UserDAO dao = new UserDAO();
        boolean success = dao.register(name, pass); // 或者 dao.register(user)

        if (success) {
            // 5. 注册成功，跳转到登录页面，并提示
            request.setAttribute("msg", "注册成功，请登录！");
            request.getRequestDispatcher("login.jsp").forward(request, response);
        } else {
            // 6. 注册失败（如用户名已存在），返回注册页
            request.setAttribute("error", "注册失败，用户名可能已存在");
            request.getRequestDispatcher("register.jsp").forward(request, response);
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }
}