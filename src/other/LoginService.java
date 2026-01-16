package other;
import java.util.Map;
import java.util.HashMap;
public class LoginService {

    private static Map<String, String> users = new HashMap<>();

    static {
        users.put("user1", "111");
        users.put("user2", "111");
        users.put("user3", "111");
    }

    // 在 other.LoginService 类中
    public static boolean checkLogin(String username, String password) {
        return new com.dao.UserDAO().login(username, password);
    }
}
