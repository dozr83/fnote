<style>
    DIV#editable {
        width: 400px;
        height: 300px;
        border: 1px dashed blue;
    }
</style>
<script type="text/javascript">
    var createStandardXHR = function () {
        try {
            return new window.XMLHttpRequest();
        } catch (e) {
            return false;
        }
    };
    var createActiveXHR = function () {
        try {
            return new window.ActiveXObject("Microsoft.XMLHTTP");
        } catch (e) {
            return false;
        }
    };
    var xhr;

    function createXHR() {
        var temp = createStandardXHR() || createActiveXHR();
        if (window.XDomainRequest === undefined) {
            return temp;
        } else {
            return new XDomainRequest();
        }
    }

    function uploadImg(obj) {
        xhr = createXHR();
        var fd = new FormData();
        fd.append("image", obj, "clipBoardDefault.png");
        xhr.open('POST', '/browser/uploadImag?currDir=' + encodeURIComponent("${(browserResult.currDirStr)!''}"), true);
        xhr.onreadystatechange = callBackImag;
        xhr.send(fd);
    }
    function callBackImag(){
        window.location.reload();
    }
    function paste_img(e) {
        if (e.clipboardData.items) {
            ele = e.clipboardData.items
            for (var i = 0; i < ele.length; ++i) {
                if (ele[i].kind == 'file' && ele[i].type.indexOf('image/') !== -1) {
                    var blob = ele[i].getAsFile();
                    window.URL = window.URL || window.webkitURL;
                    var blobUrl = window.URL.createObjectURL(blob);
                    var new_img = document.createElement('img');
                    new_img.setAttribute('src', blobUrl);
                    document.getElementById('editable').appendChild(new_img);
                    uploadImg(blob);
                }
                if (ele[i].kind == 'string' && ele[i].type.indexOf('plain') != -1 && ele.length < 2) {
                    ele[i].getAsString(function (s) {
                        var temp = document.getElementById('editable').innerHTML;
                        document.getElementById('editable').innerHTML = temp + s;
                    });
                }
                if (ele[i].kind == 'string' && ele[i].type.indexOf('html') != -1) {
                    ele[i].getAsString(function (s) {
                        var temp = document.getElementById('editable').innerHTML;
                        document.getElementById('editable').innerHTML = temp + s;
                    });
                }
            }
        } else {
            alert('non-chrome');
        }
    }
</script>
<h2>test image paste in browser</h2>
<div id="non-editable" style="width:250px; height:100px; border:none; overflow:hidden;">
    <p>copy the following img, then paste it into the area below</p>
</div>
<div id="editable" contenteditable="true" style="width:250px; height:100px;  overflow:auto;" onpaste="paste_img(event)"></div>
