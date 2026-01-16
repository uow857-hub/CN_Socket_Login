package com.servlet;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.net.Socket;

@WebServlet("/send")
public class SendServlet extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        String msg = req.getParameter("msg");//获取此参数
        String target = req.getParameter("target");

        HttpSession session = req.getSession();
        Socket socket = (Socket) session.getAttribute("userSocket");

        if (socket != null && msg != null) {
            // 获取输出流，注意必须加 true 开启 autoFlush
            PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);

            if ("SERVER".equals(target) && "WHO".equals(msg)) {
                // 前端心跳：请求在线列表
                out.println("WHO");
            } else if ("ALL".equals(target)) {
                // 广播协议
                out.println("BROADCAST,ALL," + msg);
            } else {
                // 私聊协议：SEND,目标用户名,内容
                out.println("SEND," + target + "," + msg);
            }
        }
    }
}