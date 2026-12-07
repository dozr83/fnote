<!DOCTYPE HTML>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=utf-8">
    <title>ipBlackUser</title>
    <#include "/common/head.ftl">
</head>
<body>

<main id="mainDiv">
    <div id="articleVue">
        <#include "/common/menu.ftl">
    </div>

    <div>
        <#if (cleared)!false>
        <p>清除ip黑名单成功</p>
        </#if>
        <p>ip黑名单：</p>
        <#list (blackIps)!{} as ip, failCount>
        ip:${ip} 次数:${failCount}<br>
        </#list>
        <br>
        <a href="/ipBlack/list?clear=true">清除ip黑名单</a>
        <br><br>
        usersession:<br>
        ${(userSessions!{})?size}<br>
        <#list (userSessions)!{} as key, loginUser>
        key:${key} pin:${(loginUser.pin)!''} sid:${(loginUser.sid)!''} <br>
        </#list>
    </div>
</main>
</body>
</html>
