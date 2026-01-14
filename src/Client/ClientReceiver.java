package Client;

import java.io.BufferedReader;

public class ClientReceiver implements Runnable {

    private BufferedReader in;

    public ClientReceiver(BufferedReader in) {
        this.in = in;
    }

    @Override
    public void run() {
        System.out.println("【接收线程已启动】"); // ⭐ 必须看到
        try {
            String msg;
            while ((msg = in.readLine()) != null) {
                System.out.println("\n【服务器消息】" + msg);
                System.out.print("> ");
            }
        } catch (Exception e) {
            System.out.println("接收线程异常结束");
        }
    }
}
