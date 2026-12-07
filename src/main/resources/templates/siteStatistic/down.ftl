<a class="btn btn-outline-secondary" href="/backAdmin/backSite?gen=true">查看备份列表</a>
<a class="btn btn-outline-secondary" href="/backAdmin/backSite?gen=true">整站备份&发送邮件</a>
<br/>
<#list (backDownInfo.downFileNames)![] as downFileName>
    <a href="/download?relativePath=${(downFileName.relativePathStr)!''}">下载${(downFileName.fileName)!''} &nbsp;(${(downFileName.extMap.lastModified)!''})</a><br/>
</#list>
<br>
