<#list (regIps)![] as regIp>
    <a href="http://${(regIp)!''}">${(regIp)!''}</a><br/>
</#list>
${(report.isError)!''}
${(report)!''}

<#if (report.isError)!false>
    <font color="red">程序环境错误需要修复!!!</font>
    <hr/>
    <form action="/config/fix" method="post">
        文件目录:
        <input type="radio" name="fullScreen" value="false">修复
        <input type="radio" name="fullScreen" value="true">不修复<br>
        <input type="submit" value="一键修复">
    </form>
</#if>

<a href="/config/info"> 查看设置</a><br>
<a href="/config/unzipBackFile"> 释放备份文件</a><br>
<a href="/ops/filesupload" title="上传备份文件">上传备份文件</a>
