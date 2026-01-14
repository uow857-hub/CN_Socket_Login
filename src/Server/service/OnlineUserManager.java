package Server.service;

import java.io.PrintWriter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class OnlineUserManager {
    // 存储用户名和对应的输出流
    private static Map<String, PrintWriter> onlineUsers = new ConcurrentHashMap<>();

    public static boolean addUser(String username, PrintWriter out) {
        if (onlineUsers.containsKey(username)) return false;
        onlineUsers.put(username, out);
        return true;
    }

    public static void removeUser(String username) { onlineUsers.remove(username); }

    public static String getOnlineUsers() {
        return String.join("|", onlineUsers.keySet());
    }

    // A发送给B的关键逻辑
    public static void sendToUser(String target, String msg) {
        PrintWriter out = onlineUsers.get(target);
        if (out != null) {
            out.println(msg); // 核心：发送给目标B的Socket
        }
    }

    public static void broadcast(String msg) {
        for (PrintWriter out : onlineUsers.values()) {
            out.println(msg);
        }
    }
}