<div id="myChartMaturity" style="width: 600px;height:300px;"></div>
<script type="text/javascript">
    var myChartArticleMaturity = echarts.init(document.getElementById('myChartMaturity'));
    myChartArticleMaturity.setOption({
        title: { text: '成熟度分析' },
        xAxis: { data: [${(maturityGram.x)!''}] },
        yAxis: {},
        series: [{
            name: '成熟度',
            type: 'bar',
            data: [${(maturityGram.y)!''}],
            itemStyle: {
                normal: {
                    label: { show: true, position: 'top', textStyle: { color: 'black', fontSize: 16 } }
                }
            }
        }]
    })
    myChartArticleMaturity.on('click',function(e){
        window.open("/article/list?buId=lastEdit&maturity="+ e.name);
    });
</script>
