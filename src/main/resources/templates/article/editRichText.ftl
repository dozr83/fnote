<!DOCTYPE HTML>
<html>
<head>
    <title id="title">f</title>
    <#include "/common/head.ftl">
</head>
<body>
<main id="mainDiv">
    <#include "/common/menu.ftl">
    <#if !(clientConfig.fullScreen!false)>
        <table style="border-color: transparent" width="100%">
            <tr>
                <td style="vertical-align:top;border-color: transparent" width="300px">
                    <div class="dtree">
                        <script type="text/javascript">${(treeScript)!''}</script>
                    </div>
                    <a href="/article/list?buId=lastEdit&rootPath=${(item.value)!''}">${(item.key)!''}</a> <br/>
                </td>
                <td style="vertical-align:top;border-color: transparent">
                    <#include "/article/editRichText_tiny.ftl">
                </td>
            </tr>
        </table>
    <#else>
        <#include "/article/editRichText_tiny.ftl">
    </#if>
</main>
</body>
</html>
