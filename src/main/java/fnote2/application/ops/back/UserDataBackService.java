package fnote2.application.ops.back;

import java.io.IOException;

/**
 * 备份服务
 *
 * @author dozr83
 */
public interface UserDataBackService {
    /**
     * 备份用户的博客内容
     * 生成压缩文件，并把压缩文件发到用户的邮箱
     *
     * @param pin
     */
    void backSiteAndSendEmail(String pin) throws IOException;




}
