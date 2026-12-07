<#if (exception)??>
    <#if (exception.class.simpleName)!'' == 'NoSuchMethodException'>
        404! 您请求的内容不存在
    <#else>
        出错了：${(exception.message)!''}
    </#if>
<#else>系统错误</#if>
