<ul style="padding: 0px">
    <#list (list)![] as article>
        <li class="repo-list-item">
            <div class="entry-header">
                <span>${(article.articleOperations)!''}</span> &nbsp;&nbsp;&nbsp;&nbsp;
            </div>
            <!-- 只改这里：text → utext 就完了！ -->
            <span>${(article.hrefTitle)!''}</span>
        </li>
    </#list>
</ul>
