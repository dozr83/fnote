<!DOCTYPE HTML>
<html>
<head>
    <#include "/common/head.ftl">
    <script language="javascript">
        function sendDynPwd() {
            fetch('${(flyContext.requestConfig.domainUrl)!''}login/sendDynPwd?' + 'pin=' + document.getElementById('pin').value, {
                method: 'GET', credentials: 'include'
            }).then(res => res.text()).then(res => alert(res)).catch(e => console.log("Oops, error", e));
        }

        // 本地调试用：直接取回动态密码并填入密码框（对应 /login/getDynPwd 调试接口）
        function showDynPwd() {
            fetch('${(flyContext.requestConfig.domainUrl)!''}login/getDynPwd?' + 'pin=' + document.getElementById('pin').value, {
                method: 'GET', credentials: 'include'
            }).then(res => res.text()).then(res => {
                document.getElementById('password').value = res;
                alert(res);
            }).catch(e => console.log("Oops, error", e));
        }
    </script>
</head>
<body>

<main id="mainDiv">
    <form name="loginForm" id="loginForm" action="/login/login" method="post">
        <input type="text" class="form-control mb-3" id="pin" name="pin" placeholder="输入用户名">
        <button type="button" class="btn btn-outline-secondary mb-3" onclick="sendDynPwd()"> 发送密码</button>
        <button type="button" class="btn btn-outline-secondary mb-3" onclick="showDynPwd()"> 显示密码</button>
        <input type="password" class="form-control mb-3" id="password" name="password" placeholder="请输入注册邮箱收到的密码">
        <input type="submit" value="登录" class="btn btn-outline-secondary">
    </form>
</main>

<#include "/common/bottom.ftl">
</body>
</html>
