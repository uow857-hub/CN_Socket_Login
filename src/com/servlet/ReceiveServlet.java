package com.servlet;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;

@WebServlet("/receive")//按钮 映射
public class ReceiveServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // 1. 强制设置响应编码
        resp.setContentType("text/plain;charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession();
        Socket socket = (Socket) session.getAttribute("userSocket");//获取

        // 如果 Socket 丢失或关闭，直接返回
        if (socket == null || socket.isClosed()) {
            return;
        }

        try {
            // 获取输入流
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();

            // ==========================================
            // 【核心修复点】将 if 改为 while，循环读取所有积压消息
            // ==========================================
            while (in.ready()) {
                String line = in.readLine();
                if (line != null && !line.trim().isEmpty()) {
                    // 使用换行符分隔多条消息，供前端 split 使用
                    sb.append(line).append("\n");
                }
            }

            // 如果读到了数据，才返回给前端
            if (sb.length() > 0) {
                // System.out.println("转发消息给前端: " + sb.toString()); // 调试用
                resp.getWriter().write(sb.toString());
            }

        } catch (Exception e) {
            e.printStackTrace();
            // 异常时不输出内容，避免前端解析错误
        }
    }
}