package com.socket;

import java.net.ServerSocket;
import java.net.Socket;

public class LoginServer {

    public static void main(String[] args) {
        int port = 8888;
        System.out.println("【服务器启动中】...");

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("【服务器已启动】监听端口 " + port);

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("客户端连接：" + socket.getInetAddress());

                // 为每个客户端创建一个处理线程
                new Thread(new ClientHandler(socket)).start();
            }

        } catch (Exception e) {
            System.out.println("服务器启动失败");
            e.printStackTrace();
        }
    }
}
