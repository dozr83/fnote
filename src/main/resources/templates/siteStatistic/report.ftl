<!DOCTYPE HTML>
<html>
<head>
    <#include "/common/head.ftl">
    <script src="https://cdn.staticfile.org/echarts/4.3.0/echarts.min.js"></script>
</head>
<body>

<main id="mainDiv">
    <#include "/common/menu.ftl">

    <div class="d-flex flex-wrap">
        <#include "/siteStatistic/report-maturity.ftl">
        <#include "/siteStatistic/report-articleSize.ftl">
        <#include "/siteStatistic/report-article-year-create.ftl">
        <#include "/siteStatistic/report-article-year-modify.ftl">
        <#include "/siteStatistic/report-article-length.ftl">
        <#include "/siteStatistic/report-FileSize.ftl">
        <#include "/siteStatistic/report-FileNum.ftl">
    </div>
</main>
</body>
</html>
