<div id="myChartArticleYearModify" style="width: 300px;height:300px;"></div>
<script type="text/javascript">
    var myChartArticleYearModify = echarts.init(document.getElementById('myChartArticleYearModify'));
    myChartArticleYearModify.setOption({
        title: { text: '文章更新时间' },
        xAxis: { data: [${(articleYearModifyGram.x)!''}] },
        yAxis: {},
        series: [{
            name: '数量',
            type: 'bar',
            data: [${(articleYearModifyGram.y)!''}],
            itemStyle: {
                normal: {
                    label: { show: true, position: 'top', textStyle: { color: 'black', fontSize: 16 } }
                }
            }
        }]
    })
</script>
