<div id="myChartFileNum" style="width: 300px;height:300px;"></div>
<script type="text/javascript">
    var myChartFileNum = echarts.init(document.getElementById('myChartFileNum'));
    myChartFileNum.setOption({
        title: { text: '文件数量' },
        series: [{
            name: '文件数量${(siteStatistic.fileNumSize)!''}',
            type: 'pie',
            radius: '55%',
            data: [
                {value:${(siteStatistic.articlesSize)!0}, name: '文章${(siteStatistic.articlesSize)!0}'},
                {value:${(siteStatistic.fileNumImg)!0}, name: '图片${(siteStatistic.fileNumImg)!0}'},
                {value:${(siteStatistic.fileNumOther)!0}, name: '文件${(siteStatistic.fileNumOther)!0}'}
            ]
        }]
    })
</script>
