<!DOCTYPE HTML>
<html>
<head>
    <title id="title">f</title>
    <#include "/common/head.ftl">
    <#if ((cplArticle.extId)!0) == 841 || ((cplArticle.extId)!0) == 625>
        <link href="/style/tableContent.css" rel="stylesheet" type="text/css"/>
    </#if>
</head>
<body>
<main id="mainDiv">
    <#include "/common/menu.ftl">
    <div class="entry-header">
        <a href="javascript:check()" target="_self">提交变动</a>
    </div>
    <#if !(clientConfig.fullScreen!false)>
        <table style="border-color: transparent" width="100%">
            <tr>
                <td style="vertical-align:top;border-color: transparent">
                    <#include "/article/editMdArticle_1.ftl">
                </td>
                <td style="vertical-align:top;border-color: transparent" width="300px">
                    <br/> <br/> <br/> <br/>
                    <#include "/common/dtree.ftl">
                    <a href="/article/list?buId=lastEdit&rootPath=${(item.value)!''}">${(item.key)!''}</a> <br/>
                </td>
            </tr>
        </table>
    <#else>
        <#include "/article/editMdArticle_1.ftl">
    </#if>
</main>
</body>
</html>
