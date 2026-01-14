package Server;

import Server.service.LoginService;
import Server.service.OnlineUserManager;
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

                // 处理心跳和在线列表请求
                if ("WHO".equalsIgnoreCase(msg)) {
                    out.println("USER_LIST,SERVER," + OnlineUserManager.getOnlineUsers());
                    continue;
                }

                String[] data = msg.split(",");
                if (data.length < 3) continue;

                String cmd = data[0].toUpperCase();
                String target = data[1];
                String content = data[2];

                switch (cmd) {
                    case "LOGIN":
                        if (LoginService.checkLogin(target, content)) {
                            if (OnlineUserManager.addUser(target, out)) {
                                this.currentUser = target; // 必须赋值
                                out.println("LOGIN_SUCCESS");
                            } else { out.println("ALREADY_ONLINE"); }
                        } else { out.println("LOGIN_FAIL"); }
                        break;
                    case "SEND": // 私聊
                        if (currentUser != null) {
                            OnlineUserManager.sendToUser(target, "【私聊】" + currentUser + ": " + content);
                        }
                        break;
                    case "BROADCAST": // 广播
                        if (currentUser != null) {
                            OnlineUserManager.broadcast("【广播】" + currentUser + ": " + content);
                        }
                        break;
                }
            }
        } catch (Exception e) { closeAll(); }
    }

    private void closeAll() {
        if (currentUser != null) OnlineUserManager.removeUser(currentUser);
        try { if (socket != null) socket.close(); } catch (Exception e) {}
    }
}