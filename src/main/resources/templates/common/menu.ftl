    <style type="text/css">
        <#if !(pageConfig.pc!false)>
        .nav-link {
            display: block;
            padding: 0.5rem 0.4rem;
        }
        </#if>
    </style>

    <header id="topDiv" class="topDiv">
        <ul class="nav titleFont">
            <li class="nav-item">
                <input type="text" name="searchTitle" id="searchTitle"
                       value="${(searchTitle)!''}" size="6" onblur="globalSearch()"
                       onkeydown="if(event.keyCode==13){globalSearch();}">
            </li>

            <#list (menu.menuItems)![] as item>
                <li class="nav-item">
                    <a class="nav-link" href="${(item.href())!''}">${((item.title())!'')?html}</a>
                </li>
            </#list>

            <#if (menu.showDownMenu!false)>
                <li class="nav-item dropdown">
                    <a class="nav-link dropdown-toggle" data-toggle="dropdown" href="#">
                        <span>${((flyContext.pin)!'')?html}</span>
                    </a>
                    <div class="dropdown-menu">
                        <#list (menu.downMenuItems)![] as item>
                            <a class="dropdown-item" href="${(item.href())!''}">${((item.title())!'')?html}</a>
                        </#list>
                    </div>
                </li>
            </#if>
        </ul>
        <!-- 文章操作按钮-->
    </header>

    <#if ((currLocation!'') == 'viewArticleNot') && (pageConfig.pc!false)>
        <script>
            $("#topDiv").hide();
        </script>
    </#if>

    <!--强制换行,不然菜单可能点了没有反应 -->
    <div style="clear: both"></div>
