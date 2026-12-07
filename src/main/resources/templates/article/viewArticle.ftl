<!DOCTYPE HTML>
<html>
<head>
    <title id="title">
    </title>
    <#include "/common/head.ftl">
    <link href="/style/${(flyContext.viewConfig.viewArticleCss)!'viewArticleDefault.css'}" rel="stylesheet" type="text/css"/>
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
    <#include "/common/menu.ftl">
    <#if !(clientConfig??) || !(clientConfig.fullScreen!false)>
        <table style="border-color: transparent;table-layout: fixed;margin: 0 0;" width="100%">
            <tr>
                <td style="border-color: transparent;vertical-align:top;word-wrap:break-word;font-size: 0.8em; margin: 0 0;"
                    width="250px">


                    <#include "/common/dtree.ftl">
                </td>
                <td style="vertical-align:top;border-color: transparent">
                    <div class="graySecondFont" style="float: right">

                    </div>
                    <#include "/article/viewArticle_1.ftl">
                </td>
            </tr>
        </table>
    </#if>
    <#if clientConfig?? && (clientConfig.fullScreen!false)>

        <#include "/article/viewArticle_1.ftl">
    </#if>

    <script type="text/javascript">
        function AddImgClickEvent() {
            var objs = document.getElementsByTagName("img");
            for (var i = 0; i < objs.length; i++) {
                objs[i].onclick = function () {
                    window.open(this.src);
                }
                objs[i].style.cursor = "pointer";
                if (objs[i].width > 800) {
                    objs[i].height = 800 / objs[i].width * objs[i].height;
                    objs[i].width = 800;

                }
            }
        }

        AddImgClickEvent();

    </script>
    <#if !(clientConfig??) || !(clientConfig.fullScreen!false)>
        <script type="text/javascript">
            d.openAll();
        </script>
    </#if>
</main>
</body>
</html>
