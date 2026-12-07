<!DOCTYPE HTML>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=utf-8">
    <title>上传备份文件</title>
    <#include "/common/head.ftl">
</head>
<body>

<main id="mainDiv">
    <div id="articleVue">
        <#include "/common/menu.ftl">
    </div>

    <div>
        <form action="/ops/filesupload" method="post" enctype="multipart/form-data">
            <input type="file" name="file" size="30">
            <input type="submit" value="上传">
        </form>
        <p>（后台上传服务未迁移，暂为空跑）</p>
    </div>
</main>
</body>
</html>
