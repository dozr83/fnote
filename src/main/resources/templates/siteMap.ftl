<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>fnote</title>
    <style>
        body {
            padding: 20px;
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
        }
        h1 {
            margin-bottom: 20px;
            color: #333;
        }
        .tool-grid {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
            gap: 12px;
            max-width: 1400px;
        }
        .tool-btn {
            display: block;
            padding: 12px 16px;
            border: 1px solid #ccc;
            border-radius: 6px;
            background: linear-gradient(to bottom, #f8f8f8, #e8e8e8);
            text-decoration: none;
            color: #333;
            transition: all 0.2s;
        }
        .tool-btn:hover {
            background: linear-gradient(to bottom, #fff, #f0f0f0);
            border-color: #999;
        }
        .tool-btn:active {
            background: linear-gradient(to bottom, #e0e0e0, #f0f0f0);
        }
        .tool-name {
            font-size: 14px;
            font-weight: 500;
            margin-bottom: 4px;
        }
        .tool-desc {
            font-size: 12px;
            color: #666;
        }
        .section-title {
            font-size: 16px;
            font-weight: 600;
            margin-top: 30px;
            margin-bottom: 15px;
            padding-bottom: 5px;
            border-bottom: 1px solid #eee;
            color: #333;
        }
    </style>
</head>
<body>

    <div class="section-title">基本功能</div>
    <div class="tool-grid">
        <#list (configMenuItems)![] as item>
            <a href="${(item.href())!''}" class="tool-btn">
                <div class="tool-name">${((item.title())!'')?html}</div>
                <div class="tool-desc">${((item.title())!'')?html}</div>
            </a>
        </#list>
    </div>

    <#if adminMenuItems?? && adminMenuItems?size gt 0>
    <div class="section-title">管理功能</div>
    <div class="tool-grid">
        <#list adminMenuItems as item>
            <a href="${(item.href())!''}" class="tool-btn">
                <div class="tool-name">${((item.title())!'')?html}</div>
                <div class="tool-desc">${((item.title())!'')?html}</div>
            </a>
        </#list>
    </div>
    </#if>
</body>
</html>
