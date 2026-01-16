package com.servlet;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.net.Socket;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession();
        Socket s = (Socket) session.getAttribute("userSocket");
        if (s != null) {
            new PrintWriter(s.getOutputStream(), true).println("QUIT,ALL,ALL");
            s.close();
        }
        session.invalidate();//注销当前会话
        resp.sendRedirect("login.jsp");
    }
}