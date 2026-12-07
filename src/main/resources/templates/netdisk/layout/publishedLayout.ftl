<!DOCTYPE HTML>
<html>
<head>
    <#include "/common/head.ftl">
</head>
<body>
    <#if (pageConfig.mobileSite)!false>
        <div style="margin: 2px">${(screen_content)!''}</div>
    <#else>
        <main id="mainDiv">${(screen_content)!''}</main>
    </#if>
    <#include "/common/bottom.ftl">
</body>
</html>
