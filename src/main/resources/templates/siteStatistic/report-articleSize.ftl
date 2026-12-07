<div id="myChartArticleSize" style="width: 300px;height:300px;"></div>
<script type="text/javascript">
    var myChartArticleSize = echarts.init(document.getElementById('myChartArticleSize'));
    myChartArticleSize.setOption({
        title: { text: '专辑分析' },
        xAxis: { data: [${(articleSizeGram.x)!''}] },
        yAxis: {},
        series: [{
            name: '数量',
            type: 'bar',
            data: [${(articleSizeGram.y)!''}],
            itemStyle: {
                normal: {
                    label: { show: true, position: 'top', textStyle: { color: 'black', fontSize: 16 } }
                }
            }
        }]
    })
    myChartArticleSize.on('click',function(e){
        if(e.name=="文章"){
            window.open("/article/list?buId=lastEdit");
        }
    });
</script>
