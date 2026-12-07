<div id="myChartArticleYear" style="width: 300px;height:300px;"></div>
<script type="text/javascript">
    var myChartArticleYear = echarts.init(document.getElementById('myChartArticleYear'));
    myChartArticleYear.setOption({
        title: { text: '年度新增文章' },
        xAxis: { data: [${(articleYearGram.x)!''}] },
        yAxis: {},
        series: [{
            name: '数量',
            type: 'bar',
            data: [${(articleYearGram.y)!''}],
            itemStyle: {
                normal: {
                    label: { show: true, position: 'top', textStyle: { color: 'black', fontSize: 16 } }
                }
            }
        }]
    })
</script>
