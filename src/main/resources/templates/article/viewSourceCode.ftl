<!DOCTYPE HTML>
<html>
<head>
    <#include "/common/head.ftl">
</head>
<body>
<main id="mainDiv">
    <#include "/common/menu.ftl">
    <form name="addBlogForm" id="addBlogForm" action="/articleMaintain/addBlog4Md" method="post" onsubmit="return check();">
        <div class="entry-header">
            <a href="javascript:check()" target="_self">提交变动</a>
        </div>
        <input type="hidden" name="noteFileStr" value="${(alterBlogParam.noteFileStr)!''}"/>
        <#if (pageConfig.pc)!false>
            <textarea class="mdTextArea" rows="100" name="mdContent" id="mdContent">${(alterBlogParam.mdContent)!''}</textarea>
        <#else>
            <textarea class="mdTextAreaMobile" rows="25" name="mdContent" id="mdContent">${(alterBlogParam.mdContent)!''}</textarea>
        </#if>
    </form>
</main>
</body>
</html>
