<div class="modal fade" id="renameDirModal">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h4 class="modal-title">重命名文件</h4>
                <button type="button" class="close" data-dismiss="modal">&times;</button>
            </div>
            <div class="modal-body">
                名称 <input class="textfield mr-1" type="text" onKeypress="event.cancelBubble=true;" id="newName" name="newName">
            </div>
            <div class="modal-footer">
                <button class="btn btn-primary" name="Submit" onclick="submitBrowser('/browser/rename')">重命名文件</button>
            </div>
        </div>
    </div>
</div>
