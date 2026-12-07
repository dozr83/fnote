<!-- <div class="entry-header"> -->
<!-- </div> -->

<!-- 追加区域-->
<#include "/article/viewArticleAppend.ftl">
<h1 style="margin: 0 0;">${(articleInfoVo.titleHtml)!''}</h1>
<span>${(articleInfoVo.articleViewMenu)!''}</span>
<#if (localMode)!false>
    <span style="font-size: 0.8em; margin-left: 8px;">
        <a href="javascript:void(0);"
           onclick="openLocalEditor('${(cplArticle.extId)!''}')">本地编辑器打开</a>
    </span>
    <script language="javascript">
        function openLocalEditor(id) {
            $.get("/article/openLocalEditor", {id: id}, function (res) {
                if (res !== "success") {
                    alert("本地编辑器打开失败: " + res);
                }
            });
        }
    </script>
</#if>

<#if (viewCode)!false>
    <pre>${((articleInfoVo.html)!'')?html}</pre>
<#else>
    <div>${(articleInfoVo.html)!''}</div>
</#if>

<div class="entry-header">
    创建于(<span>${((articleInfoVo.createTimeStr)!'')?html}</span> )
    修改( <span>${((articleInfoVo.modifyTimeStr)!'')?html}</span> )<br/>
    文件：<span>${((noteFileStrDecode)!'')?html}</span><br/>
    /article/info?id=<span>${((cplArticle.extId)!'')?html}</span><br/>
    http://${siteDomain}/article/info?id=<span>${((cplArticle.extId)!'')?html}</span><br/>
</div>
