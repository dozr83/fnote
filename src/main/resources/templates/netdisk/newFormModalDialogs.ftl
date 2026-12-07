<form id="browserFormCreateDir" action="/browser/createDir?currDir=${(browserResult.currDirStr)!''}&sortMode=${(browserResult.sortMode4Pre)!''}" method="post">
    <div class="modal fade" id="createDirModal">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header">
                    <h4 class="modal-title">创建文件夹</h4>
                    <button type="button" class="close" data-dismiss="modal">&times;</button>
                </div>
                <div class="modal-body">
                    文件夹名称 <input class="textfield mr-1" type="text" onKeypress="event.cancelBubble=true;" id="dirName" name="dirName">
                </div>
                <div class="modal-footer">
                    <input type="Submit" class="btn btn-primary" name="Submit" value="创建文件夹">
                </div>
            </div>
        </div>
    </div>
</form>

<form class="formular2" style="display: inline" action="/browser/upload?currDir=${(browserResult.currDirStr)!''}&sortMode=${(browserResult.sortMode4Pre)!''}" enctype="multipart/form-data" method="POST">
    <div class="modal fade" id="fileUploadModal">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header">
                    <h4 class="modal-title">文件长传</h4>
                    <button type="button" class="close" data-dismiss="modal">&times;</button>
                </div>
                <div class="modal-body">
                    <input type="file" class="textfield" onKeypress="event.cancelBubble=true;" name="myFile">
                </div>
                <div class="modal-footer">
                    <input type="Submit" class="btn btn-primary" name="Submit" value="上传">
                </div>
            </div>
        </div>
    </div>
</form>
