<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>聊天室 - <%= session.getAttribute("username") %></title>
    <style>
        body { font-family: 'Microsoft YaHei', sans-serif; background: #f0f2f5; display: flex; justify-content: center; height: 100vh; margin: 0; align-items: center; }
        .container { width: 900px; height: 600px; display: flex; background: #fff; box-shadow: 0 10px 25px rgba(0,0,0,0.1); border-radius: 10px; overflow: hidden; }
        .sidebar { width: 240px; background: #2c3e50; color: #fff; display: flex; flex-direction: column; }
        .sidebar h3 { padding: 20px; background: #1a252f; margin: 0; font-size: 15px; border-bottom: 1px solid #34495e; }
        #userList { flex: 1; list-style: none; padding: 0; margin: 0; overflow-y: auto; }
        #userList li { padding: 15px 20px; border-bottom: 1px solid #34495e; cursor: pointer; transition: 0.2s; }
        #userList li:hover { background: #3e5871; }
        #userList li.active { background: #3498db; }
        .main { flex: 1; display: flex; flex-direction: column; padding: 20px; }
        #chat { flex: 1; margin-bottom: 15px; padding: 15px; border: 1px solid #ddd; border-radius: 5px; overflow-y: auto; background: #fafafa; font-size: 14px; }
        .msg-item { margin-bottom: 8px; border-bottom: 1px solid #eee; padding-bottom: 4px; word-break: break-all; }
        .input-group { display: flex; gap: 10px; }
        #msg { flex: 1; padding: 12px; border: 1px solid #ccc; border-radius: 4px; outline: none; }
        .send-btn { padding: 10px 25px; background: #3498db; color: #fff; border: none; border-radius: 4px; cursor: pointer; font-weight: bold; }
    </style>
</head>
<body>
<div class="container">
    <div class="sidebar">
        <h3>在线用户</h3>
        <ul id="userList">
            <li id="li-ALL" class="active" onclick="setTarget('ALL')">📢 所有人</li>
        </ul>
        <div style="padding:15px; background:#1a252f; font-size:12px;">
            用户: <b><%= session.getAttribute("username") %></b> |
            <a href="logout" style="color:#ff7675; text-decoration:none">退出</a>
        </div>
    </div>
    <div class="main">
        <div style="margin-bottom:10px;">正在发送给: <b id="targetName" style="color:#3498db">所有人</b></div>
        <div id="chat"></div>
        <div class="input-group">
            <input type="hidden" id="target" value="ALL">
            <input type="text" id="msg" placeholder="输入消息..." onkeypress="if(event.keyCode==13) send()">
            <button class="send-btn" onclick="send()">发送</button>
        </div>
    </div>
</div>

<script>
    var myName = "<%= session.getAttribute("username") %>";

    function setTarget(t) {
        document.getElementById('target').value = t;
        document.getElementById('targetName').innerText = (t === 'ALL' ? '所有人' : t);

        var items = document.querySelectorAll('#userList li');
        for(var i=0; i<items.length; i++) items[i].classList.remove('active');

        var activeLi = document.getElementById('li-' + t) || document.getElementById('li-ALL');
        if(activeLi) activeLi.classList.add('active');
    }

    function send() {
        var mInput = document.getElementById('msg');
        var t = document.getElementById('target').value;
        var m = mInput.value.trim();
        if(!m) return;

        fetch("send", {
            method: "POST",
            headers: {"Content-Type":"application/x-www-form-urlencoded"},
            body: "msg=" + encodeURIComponent(m) + "&target=" + encodeURIComponent(t)
        });

        // 只有发送成功才在本地显示
        appendChat("【我 -> " + t + "】: " + m);
        mInput.value = "";
    }

    function appendChat(txt) {
        if(!txt) return;
        var chat = document.getElementById('chat');
        var div = document.createElement("div");
        div.className = "msg-item";
        div.innerText = txt;
        chat.appendChild(div);
        chat.scrollTop = chat.scrollHeight;
    }

    function refresh() {
        fetch("receive").then(function(r){ return r.text(); }).then(function(t) {
            if(!t || t.trim() === "") return;

            // ==========================================
            // 【核心修复点】按换行符拆分，逐行处理
            // ==========================================
            var lines = t.split("\n");
            for(var i=0; i<lines.length; i++) {
                var line = lines[i].trim();
                if(!line) continue;

                if(line.indexOf("USER_LIST") === 0) {
                    var parts = line.split(",");
                    if(parts.length >= 3) renderUsers(parts[2]);
                } else {
                    appendChat(line);
                }
            }
        });

        // 心跳：获取在线名单
        fetch("send", {
            method: "POST",
            headers: {"Content-Type":"application/x-www-form-urlencoded"},
            body: "msg=WHO&target=SERVER"
        });
    }

    function renderUsers(usersStr) {
        var list = document.getElementById('userList');
        var currentTarget = document.getElementById('target').value;
        var users = usersStr.split("|");

        var html = '';
        var allActiveClass = (currentTarget === 'ALL' ? 'active' : '');
        html += '<li id="li-ALL" class="' + allActiveClass + '" onclick="setTarget(\'ALL\')">📢 所有人</li>';

        for(var i=0; i<users.length; i++) {
            var name = users[i].trim();
            if(name && name !== myName) {
                var activeClass = (currentTarget === name ? 'active' : '');
                html += '<li id="li-' + name + '" class="' + activeClass + '" onclick="setTarget(\'' + name + '\')">👤 ' + name + '</li>';
            }
        }
        list.innerHTML = html;
    }

    setInterval(refresh, 1500);
</script>
</body>
</html>