<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>用户注册</title>
    <style>
        body { font-family: Arial, sans-serif; display: flex; justify-content: center; padding-top: 50px; }
        .reg-container { border: 1px solid #ccc; padding: 20px; border-radius: 8px; box-shadow: 2px 2px 10px #eee; }
        .error { color: red; font-size: 0.8em; }
        .item { margin-bottom: 15px; }
    </style>
</head>
<body>

<div class="reg-container">
    <h2>新用户注册</h2>

    <%-- 显示 Servlet 传回来的错误消息 --%>
    <p class="error">${requestScope.error}</p>

    <form action="RegisterServlet" method="post" onsubmit="return validateForm()">
        <div class="item">
            用户名: <br>
            <input type="text" name="username" id="username" required>
        </div>
        <div class="item">
            密 码: <br>
            <input type="password" name="password" id="password" required>
        </div>
        <div class="item">
            确认密码: <br>
            <input type="password" id="repassword" required>
        </div>
        <div class="item">
            <input type="submit" value="立即注册">
            <a href="login.jsp" style="font-size: 0.8em; margin-left: 10px;">已有账号？去登录</a>
        </div>
    </form>
</div>

<script>
    // 简单的 JavaScript 校验，防止用户两次密码输入不一致
    function validateForm() {
        var pass = document.getElementById("password").value;
        var repass = document.getElementById("repassword").value;
        if (pass !== repass) {
            alert("两次输入的密码不一致！");
            return false;
        }
        return true;
    }
</script>

</body>
</html>