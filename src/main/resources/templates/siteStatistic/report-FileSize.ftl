<div id="myChartFileSize" style="width: 300px;height:300px;"></div>
<script type="text/javascript">
    var myChartFileSize = echarts.init(document.getElementById('myChartFileSize'));
    myChartFileSize.setOption({
        title: { text: '空间使用' },
        series: [{
            name: '空间使用${(siteStatistic.fileSizeDispay)!''}',
            type: 'pie',
            radius: '55%',
            data: [
                {value:${(siteStatistic.fileSizeImg)!0}, name: '图片${(fileUtils.byteCountToDisplaySize((siteStatistic.fileSizeImg)!0))!''}'},
                {value:${(siteStatistic.fileSizeOther)!0}, name: '文件${(fileUtils.byteCountToDisplaySize((siteStatistic.fileSizeOther)!0))!''}'}
            ]
        }]
    })
</script>
