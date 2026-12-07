<!DOCTYPE HTML>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=utf-8">
    <title>检查文件清单</title>
    <#include "/common/head.ftl">
</head>
<body>

<main id="mainDiv">
    <div id="articleVue">
        <#include "/common/menu.ftl">
    </div>

    <div>
        <a href="/ops/checkDirDiff">检查文件夹差异</a> <a href="/ops/checkVersion">输出文件清单</a> <a href="/ops/checkDirVersion">检查文件清单</a> <a href="/ops/git">Git</a>
        <hr/>
        <form action="/ops/checkDirVersion" method="post">
            文件： <input type="text" name="checkDir" value="${(checkDir)!''}" size="200"> <br/>
            MD5：
            <textarea rows="20" cols="100" name="inputStr">${(inputStr)!''}</textarea> <br/>
            <input type="submit" value="检查文件清单">
        </form>
        <textarea rows="20" cols="100"></textarea>
        <p>（后台对比服务未迁移，暂为空跑）</p>
    </div>
</main>
</body>
</html>
