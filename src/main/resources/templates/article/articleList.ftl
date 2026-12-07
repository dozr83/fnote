<!DOCTYPE HTML>
<html>
<head>
    <title id="title">
    </title>
    <#include "/common/head.ftl">
</head>
<body>

<main id="mainDiv">
    <#include "/common/menu.ftl">
    <div style="clear: both"></div>
    <div class="entry-header">
        <span>${((menuTopRight)!'')?html}</span>
    </div>

    <#if !(clientConfig.fullScreen!false)>
        <table style="border-color: transparent;table-layout: fixed;" width="100%">
            <tr>
                <td style="vertical-align:top;word-wrap:break-word;font-size: 0.8em;" width="250px">
                    <div class="dtree">
                        <script type="text/javascript">${(treeScript)!''}</script>
                    </div>

                    <!-- 只修改了这里：增加空值判断，解决item空指针报错 -->
                    <#if item??>
                        <a href="/article/list?buId=lastEdit&rootPath=${(item.value)!''}">${((item.key)!'')?html}</a> <br/>
                    </#if>

                </td>
                <td style="vertical-align:top">
                    <#include "/article/articleList_1.ftl">
                </td>
            </tr>
        </table>
    <#else>
        <#include "/article/articleList_1.ftl">
    </#if>
</main>

</body>
</html>
