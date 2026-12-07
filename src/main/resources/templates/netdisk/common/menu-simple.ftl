<#if !(hiddenMenu!false)>
<div id="topDiv" class="titleFont">
    <div class="row">
        <#if (flyContext.login)!false>
            <div class="pull-left">
               <ul class="nav titleFont">
                   <li class="nav-item"><a class="nav-link" href="/articleMaintain/toAddBlog">»加</a></li>
                   <li class="nav-item"><a class="nav-link" href="/article/list?buId=lastEdit" title="修改过的博客">»近</a></li>
                   <#if (articleView)??>
                       <li class="nav-item"><a class="nav-link" href="/article/info?id=${(articleView.id)!''}&append=true" target="_self">»追</a></li>
                       <#if (articleView.mdEditor)!false>
                           <li class="nav-item"><a class="nav-link" href="/articleMaintain/toEditArticle?id=${(articleView.id)!''}">»修</a></li>
                       </#if>
                   </#if>
                   <li class="dropdown"><input type="text" name="searchTitle" id="searchTitle" value="${(searchTitle)!''}" size="6" onblur="globalSearch()"></li>
               </ul>
            </div>
        </#if>
    </div>
</div>
</#if>
<#if (pageConfig.fullScreen)!false>
<script>
    $("#topDiv").hide();
</script>
</#if>
