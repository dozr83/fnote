<div id="myChartArticleLength" style="width: 300px;height:300px;"></div>
<script type="text/javascript">
    var myChartArticleLength = echarts.init(document.getElementById('myChartArticleLength'));
    myChartArticleLength.setOption({
        title: { text: '文章长度分析' },
        xAxis: { data: [${(articleLengthGram.x)!''}] },
        yAxis: {},
        series: [{
            name: '数量',
            type: 'bar',
            data: [${(articleLengthGram.y)!''}],
            itemStyle: {
                normal: {
                    label: { show: true, position: 'top', textStyle: { color: 'black', fontSize: 16 } }
                }
            }
        }]
    })
</script>
