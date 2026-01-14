package web;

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
        String u = req.getParameter("username");
        String p = req.getParameter("password");

        Socket s = new Socket();
        try {
            s.connect(new InetSocketAddress("127.0.0.1", 8888), 3000); // 3秒连接超时
            s.setSoTimeout(3000); // 3秒读取超时

            PrintWriter out = new PrintWriter(new OutputStreamWriter(s.getOutputStream(), "UTF-8"), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), "UTF-8"));

            out.println("LOGIN," + u + "," + p);
            String res = in.readLine();

            if ("LOGIN_SUCCESS".equals(res)) {
                HttpSession sess = req.getSession();
                sess.setAttribute("userSocket", s);
                sess.setAttribute("username", u);
                resp.sendRedirect("chat.jsp");
            } else {
                s.close();
                resp.sendRedirect("login.jsp?error=1");
            }
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect("login.jsp?error=server_down");
        }
    }
}