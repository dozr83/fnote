<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
    <#include "/common/head.ftl">
    <script type="text/javascript" src="/netdisk/js/fileBrowser.js"></script>
    <title>${((browserResult.currDir)!'')?html}</title>
    <#if !(pageConfig.pc!false)>
    <style type="text/css">
        #mainDiv {
            margin: 2px;
            padding: 0px;
            overflow: hidden;
            border-radius: 0px;
            border: none;
        }
    </style>
    </#if>
</head>
<body>
<div id="mainDiv">
    <#list (images)![] as image><div>${(image)!''}</div></#list>
</div>
<#include "/common/bottom.ftl">
</body>
</html>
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
