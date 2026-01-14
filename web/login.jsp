<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>系统登录</title>
    <style>
        body { font-family: sans-serif; background: #f0f2f5; display: flex; align-items: center; justify-content: center; height: 100vh; margin: 0; }
        .login-card { background: white; padding: 40px; border-radius: 8px; box-shadow: 0 4px 12px rgba(0,0,0,0.1); width: 320px; text-align: center; }
        .form-group { margin-bottom: 15px; text-align: left; }
        .form-group input { width: 100%; padding: 10px; border: 1px solid #ddd; border-radius: 4px; box-sizing: border-box; }
        .error-msg { background: #fff1f0; color: #f5222d; padding: 10px; border-radius: 4px; margin-bottom: 15px; font-size: 13px; border: 1px solid #ffa39e; }
        button { width: 100%; padding: 10px; background: #1890ff; color: white; border: none; border-radius: 4px; cursor: pointer; }
    </style>
</head>
<body>
<div class="login-card">
    <h2>登录</h2>
    <%
        String err = request.getParameter("error");
        if (err != null) {
    %>
    <div class="error-msg">
        <%
            if("server_down".equals(err)) out.print("服务器未启动或连接超时");
            else if("already".equals(err)) out.print("该账号已在别处登录");
            else out.print("用户名或密码错误");
        %>
    </div>
    <% } %>
    <form action="login" method="post">
        <div class="form-group"><input type="text" name="username" placeholder="用户名" required></div>
        <div class="form-group"><input type="password" name="password" placeholder="密码" required></div>
        <button type="submit">进入聊天室</button>
    </form>
</div>
</body>
</html>