package com.socket;
import com.dao.MessageDAO;
import other.LoginService;

import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private Socket socket;
    private String currentUser = null;
    private BufferedReader in;
    private PrintWriter out;

    public ClientHandler(Socket socket) { this.socket = socket; }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8")), true);

            String msg;
            while ((msg = in.readLine()) != null) {
                msg = msg.trim();
                if (msg.isEmpty()) continue;

                if ("WHO".equalsIgnoreCase(msg)) {
                    out.println("USER_LIST,SERVER," + OnlineUserManager.getOnlineUsers());
                    continue;
                }

                String[] data = msg.split(",");
                if (data.length < 2) continue; // 修改判断条件，QUIT 只有两个参数

                String cmd = data[0].toUpperCase();
                String target = data[1]; // 在 QUIT 时这是用户名，在 SEND 时这是接收者
                String content = data.length > 2 ? data[2] : ""; // 处理参数不足的情况

                switch (cmd) {
                    case "LOGIN":
                        // 这里的 LoginService 内部应已改为调用 UserDAO
                        if (LoginService.checkLogin(target, content)) {
                            if (OnlineUserManager.addUser(target, out)) {
                                this.currentUser = target;
                                out.println("LOGIN_SUCCESS");
                            } else { out.println("ALREADY_ONLINE"); }
                        } else { out.println("LOGIN_FAIL"); }
                        break;

                    case "SEND": // 私聊
                        if (currentUser != null) {
                            // 1. 先转发消息
                            OnlineUserManager.sendToUser(target, "【私聊】" + currentUser + ": " + content);
                            // 2. 存入数据库持久化
                            new MessageDAO().saveMessage(currentUser, target, content);
                        }
                        break;

                    case "BROADCAST": // 广播
                        if (currentUser != null) {
                            // 1. 全员广播
                            OnlineUserManager.broadcast("【广播】" + currentUser + ": " + content);
                            // 2. 存入数据库，接收者记为 "ALL"
                            new MessageDAO().saveMessage(currentUser, "ALL", content);
                        }
                        break;

                    case "QUIT": // 处理登出指令
                        System.out.println("用户请求下线: " + target);
                        // 只要跳出循环或调用 closeAll()，finally 或 catch 就会处理下线
                        return; // 结束 run 方法，触发下线的清理工作
                }
            }
        } catch (Exception e) {
            System.err.println("连接异常: " + e.getMessage());
        } finally {
            // 统一清理：无论是用户主动 QUIT 还是异常断开
            handleOffline();
            closeAll();
        }
    }

    /**
     * 抽取下线处理逻辑
     */
    private void handleOffline() {
        if (this.currentUser != null) {
            OnlineUserManager.removeUser(this.currentUser);
            System.out.println("用户 " + this.currentUser + " 已从在线列表移除");
        }
    }

    private void closeAll() {
        if (currentUser != null) OnlineUserManager.removeUser(currentUser);
        try { if (socket != null) socket.close(); } catch (Exception e) {}
    }
}