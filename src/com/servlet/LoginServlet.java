package com.servlet;
import com.dao.UserDAO;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        // 你已经获取了用户名和密码，存放在变量 u 和 p 中
        String u = req.getParameter("username");
        String p = req.getParameter("password");
        System.out.println("========== 调试信息 ==========");
        System.out.println("前端接收到的用户名: " + u);
        System.out.println("前端接收到的密码: " + p);
        Socket s = new Socket();
        try {
            s.connect(new InetSocketAddress("127.0.0.1", 8888), 3000);
            s.setSoTimeout(3000);

            PrintWriter out = new PrintWriter(new OutputStreamWriter(s.getOutputStream(), "UTF-8"), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), "UTF-8"));

            out.println("LOGIN," + u + "," + p);
            String res = in.readLine();

            // --- 以下是修改重点 ---
            // 删除报错的 request.getParameter 行，直接使用上面已经定义好的 u 和 p
            UserDAO userDAO = new UserDAO();
            boolean isSuccess = userDAO.login(u, p);

// --- 新增调试代码 Start ---
            System.out.println("数据库匹配结果: " + isSuccess);
            System.out.println("============================");
            if (userDAO.login(u, p)) { // 使用变量 u 和 p 进行数据库验证

                HttpSession sess = req.getSession(); // 注意这里使用的是方法参数 req
                sess.setAttribute("userSocket", s);
                sess.setAttribute("username", u);
                resp.sendRedirect("chat.jsp");
            } else {
                s.close();
                resp.sendRedirect("login.jsp?error=1");
            }
            // ----------------------

        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect("login.jsp?error=server_down");
        }
    }
}