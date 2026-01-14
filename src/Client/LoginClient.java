package Client;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class LoginClient {

    public static void main(String[] args) {

        String host = "127.0.0.1";
        int port = 8888;

        Socket socket = null;

        try {
            socket = new Socket(host, port);
            System.out.println("已连接到服务器");

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(
                    socket.getOutputStream(), true);

            Scanner scanner = new Scanner(System.in);

            // ===== 登录阶段 =====
            while (true) {
                System.out.print("用户名：");
                String username = scanner.nextLine();

                System.out.print("密码：");
                String password = scanner.nextLine();

                out.println("LOGIN," + username + "," + password);

                String result = in.readLine();
                System.out.println("服务器返回：" + result);

                if ("LOGIN_SUCCESS".equals(result)) {
                    System.out.println("登录成功，开始聊天");

                    // 启动接收线程
                    new Thread(new ClientReceiver(in)).start();
                    break; // ⭐ 退出登录循环
                }
            }

            // ===== 聊天阶段 =====
            while (true) {
                String input = scanner.nextLine();

                // WHO：查看在线用户
                if (input.equalsIgnoreCase("/who")) {
                    out.println("WHO");
                    continue;
                }

                if ("exit".equalsIgnoreCase(input)) {
                    out.println("LOGOUT");
                    break;
                }

                // 私聊：/send user msg
                if (input.startsWith("/send ")) {
                    String[] parts = input.split(" ", 3);
                    if (parts.length < 3) {
                        System.out.println("用法：/send 用户名 消息");
                        continue;
                    }
                    String targetUser = parts[1];
                    String msg = parts[2];
                    out.println("SEND," + targetUser + "," + msg);
                    continue;
                }

                // 广播：/all msg
                if (input.startsWith("/all ")) {
                    String msg = input.substring(5);
                    out.println("BROADCAST,ALL," + msg);
                    continue;
                }

                System.out.println("未知命令：");
                System.out.println("/send 用户名 消息");
                System.out.println("/all 消息");
            }


        } catch (Exception e) {
            System.out.println("客户端异常");
            e.printStackTrace();
        } finally {
            try {
                if (socket != null) {
                    socket.close();
                }
                System.out.println("客户端退出");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
