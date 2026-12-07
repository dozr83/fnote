<script language="javascript">
    //验证审核意见
    function check() {
        var mdContent = document.getElementById("mdContent").value;
        if (mdContent == '') {
            alert("内容不能为空!");
            return false;
        }
        return document.forms[0].submit();
    }

    function ajaxSave() {
        jQuery.ajax({
            type: "POST",
            dataType: "text",
            url: "/articleMaintain/ajaxSave.do",
            data: $('#addBlogForm').serialize(),
            success: function (str) {
                // alert(str);
            },
            error: function (XMLHttpResponse) {
                alert("error");
            }
        });
    }

    // setInterval("ajaxSave()", 5 * 1000);
</script>
<#if (add)!false>
    目录（空代表默认目录）： <span>${((rootPath)!'')?html}</span>
</#if>
<form name="addBlogForm" id="addBlogForm" action="/articleMaintain/addBlog4Md" method="post"
      onsubmit="return check();">

    <input type="hidden" name="noteFileStr" value="${(alterBlogParam.noteFileStr)!''}"/>
    <input type="hidden" name="edithome" value="${(edithome)!''}"/>
    <#if (pageConfig.pc)!false>
    <textarea class="mdTextArea" rows="100" name="mdContent"
              id="mdContent">${((alterBlogParam.mdContent)!'')?html}</textarea>
    <#else>
    <textarea class="mdTextAreaMobile" rows="25" name="mdContent"
              id="mdContent">${((alterBlogParam.mdContent)!'')?html}</textarea>
    </#if>
</form>
<script>
    var mulcontentTip = "${(addArticleManual)!''}";
    var t = document.getElementById('mdContent');
    if (t.value == '') {
        t.value = mulcontentTip;
    }

    t.onfocus = function () {
        if (this.value == mulcontentTip) {
            this.value = '';
        }
    };

    t.onblur = function () {
        if (this.value == '') {
            this.value = mulcontentTip;
        }
    };
</script>
