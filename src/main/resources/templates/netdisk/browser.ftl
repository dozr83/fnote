<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN"
        "http://www.w3.org/TR/html4/loose.dtd">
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
    <script language="javascript">
        function copyText(str) {
            var hiddenInput = document.createElement('input');
            hiddenInput.value = str;
            document.body.appendChild(hiddenInput);
            hiddenInput.select();
            document.execCommand("Copy");
            hiddenInput.className = 'oInput';
            hiddenInput.style.display = 'none';
            alert('复制成功');
        }

        function submitBrowser(actionUrl) {
            var browserForm = document.getElementById("browserForm");
            browserForm.action = actionUrl;
            return browserForm.submit();
        }

        function submitFileOperation(opType) {
            var browserForm = document.getElementById("browserForm");
            var inputValue = $("#inputValue").val();
            if (inputValue == '') {
                alert("输入不能为空!");
                return false;
            }
            browserForm.action = "/browser/" + opType + "?inputValue=" + inputValue + "&currDir=" + encodeURIComponent("${(browserResult.currDirStr)!''}") + "&sortMode=${(browserResult.sortMode4Pre)!''}";
            browserForm.submit();
        }

        function submitFileOperationNoInput(opType) {
            var browserForm = document.getElementById("browserForm");
            browserForm.action = "/browser/" + opType + "?currDir=" + encodeURIComponent("${(browserResult.currDirStr)!''}") + "&sortMode=${(browserResult.sortMode4Pre)!''}";
            browserForm.submit();
        }
    </script>
</head>
<body>

<div id="mainDiv">
    <#if !(clientConfig.fullScreen!false)>
        <table style="border-color: transparent" width="100%">
            <tr>
                <td style="border-color: transparent;vertical-align:top;word-wrap:break-word;font-size: 0.8em;" width="300px">
                    <#include "/common/dtree.ftl">
                </td>
                <td style="vertical-align:top;border-color: transparent">
                    <#include "/netdisk/browser_1.ftl">
                    <#include "/netdisk/uploadImg.ftl">
                </td>
            </tr>
        </table>
    <#else>
        <#include "/netdisk/browser_1.ftl">
        <#include "/netdisk/uploadImg.ftl">
    </#if>
    <#include "/common/bottom.ftl">
</div>
</body>
</html>
