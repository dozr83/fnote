<!DOCTYPE HTML>
<html>
<head>
    <#include "/common/head.ftl">
    <script language="javascript">
        function fillEditInput(pin, email) {
            $("#pin").val(pin);
            $("#email").val(email);
            $("#opration").val("edit");
        }
    </script>
</head>
<body>

<main id="mainDiv">
    <div id="articleVue">
        <#include "/common/menu.ftl">
    </div>

    <div>
        <div>
            <table class="table">
                <thead>
                <tr>
                    <td>pin</td>
                    <td>email</td>
                    <td>开放</td>
                    <td>操作</td>
                </tr>
                </thead>
                <tbody>
                <#list (users)![] as userinfo>
                <tr>
                    <td>${(userinfo.pin)!''}</td>
                    <td>${(userinfo.userConfig.email)!''}</td>
                    <td>${(userinfo.pin)!''}</td>
                    <td><a href="javascript:fillEditInput('${(userinfo.pin)!''}','${(userinfo.userConfig.email)!''}')">Edit</a></td>
                </tr>
                </#list>
                </tbody>
            </table>
        </div>
    </div>
    <form action="/user/addOrEditUser" method="post">
        <div class="form-group">
            <label for="usr"> 操作 :</label>
            <input class="form-control" type="text" name="opration" id="opration" value="add" readonly>
        </div>
        <div class="form-group">
            <label for="usr">用户名:</label>
            <input class="form-control" name="pin" type="text" id="pin">
        </div>
        <div class="form-group">
            <label for="usr">邮箱 :</label>
            <input class="form-control" name="email" type="text" id="email">
        </div>
        <input type="submit" value="提交"/><br>
    </form>
</main>
</body>
</html>
