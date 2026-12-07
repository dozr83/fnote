<!DOCTYPE HTML>
<html>
<head>
    <#include "/common/head.ftl">
    <link href="/style/${(flyContext.viewConfig.viewArticleCss)!''}" rel="stylesheet" type="text/css"/>
    <script language="javascript">
        function check() {
            var appendPre = $("#appendPre").val();
            if (appendPre == '') {
                alert("追加内容不能为空!");
                return false;
            }
            return true;
        }
    </script>
</head>
<body>

<main id="mainDiv">
    <div id="articleVue">
        <#include "/common/menu.ftl">
        <div class="titleFont">
            <ul class="titleFont">
                <#list (menu.sitemapItems)![] as item>
                <li>
                    <a class="nav-link" href="${(item.href())!''}">${(item.title())!''}</a>
                </li>
                </#list>
            </ul>
        </div>
    </div>
</main>
</body>
</html>
