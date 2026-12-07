<#if !(pageConfig.pc!false)>
<style type="text/css">
    .nav-link { display: block; padding: 0.5rem 0.4rem; }
</style>
</#if>
<header id="topDiv" class="navbar">
    <#if !(flyContext.login!false)>
    <#else>
        <#if (flyContext.admin)!false>
            <ul class="nav titleFont">
                <li class="nav-item">
                    <input type="text" name="searchTitle" id="searchTitle" value="${(searchTitle)!''}" size="6" onblur="globalSearch()" onkeydown="if(event.keyCode==13){globalSearch();}">
                </li>
                <li class="nav-item"><a class="nav-link" href="/user/listUser" target="_self">用户管理</a></li>
                <li class="nav-item"><a class="nav-link" href="/login/loginOut">注销</a></li>
            </ul>
        <#else>
            <ul class="nav titleFont">
                <li class="nav-item">
                    <input type="text" name="searchTitle" id="searchTitle" value="${(searchTitle)!''}" size="6" onblur="globalSearch()" onkeydown="if(event.keyCode==13){globalSearch();}">
                </li>
                <#if (pageConfig.pc!false) || !(articleHo!false)>
                    <li class="nav-item"><a class="nav-link" href="/articleMaintain/toAddBlog"> 添加</a></li>
                </#if>
                <#if (articleView)??>
                    <li class="nav-item"><a class="nav-link" href="/article/info?id=${(articleView.id)!''}&append=true" target="_self">追加</a></li>
                    <#if (articleView.articleOrganize.mdEditor)!false && (articleView.articleOrganize.editMode)!-1 == 0>
                        <li class="nav-item"><a class="nav-link" href="/articleMaintain/toEditArticle?id=${(articleView.id)!''}">修改</a></li>
                    </#if>
                </#if>
                <li class="nav-item"><a class="nav-link" href="/article/list?buId=lastEdit" title="修改过的博客">近期</a></li>
                <#list (searchCounts)![] as searchCount>
                    <li class="nav-item">
                        <a class="nav-link" href="/article?title=${(searchCount.searchTitle)!''}" title="${(searchCount.count)!''}">${(searchCount.searchTitle)!''}</a> |
                    </li>
                </#list>
                <#if (pageConfig.pc!false) || !(articleHo!false)>
                    <li class="nav-item dropdown">
                        <a class="nav-link dropdown-toggle" data-toggle="dropdown" href="#">${(flyContext.pin)!''}</a>
                        <div class="dropdown-menu">
                            <a class="dropdown-item" href="/userConfig/toBrowserSet">浏览设置</a>
                            <a class="dropdown-item" href="/userConfig/toPersonalSet">个人设置</a>
                            <a class="dropdown-item" href="/backAdmin/backSite">数据备份</a>
                            <a class="dropdown-item" href="/report/viewReport">报表分析</a>
                            <a class="dropdown-item" href="/browser/list">文件管理</a>
                            <a class="dropdown-item" href="/article/viewManual?id=-1">使用说明</a>
                            <a class="dropdown-item" href="/login/loginOut">注销</a>
                        </div>
                    </li>
                </#if>
            </ul>
        </#if>
    </#if>
</header>
<#if (pageConfig.fullScreen)!false>
<script>
    $("#topDiv").hide();
</script>
</#if>
