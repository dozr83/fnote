<!DOCTYPE HTML>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=utf-8">
    <title>Git</title>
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
        <form action="/ops/git" method="post">
            <pre>
        status          cd 数据目录; git status -s
        pull            cd 数据目录; git pull
        commitAndPush   cd 数据目录; git add . ; git commit -am 'init' ; git push
            </pre>
            Git命令：
            <input type="radio" name="git" value="status"> status
            <input type="radio" name="git" value="pull"> pull
            <input type="radio" name="git" value="commitAndPush"> commitAndPush
            <input type="radio" name="git" value="pullAll"> pullAll
            <br/>
            <input type="submit">
            <br/>
            <#if (git)?? && (git)?has_content>
            ${(git)!''}:（后台 GitService 未迁移，暂为空跑）
            <#else>
            input empty
            </#if>
        </form>
    </div>
</main>
</body>
</html>
