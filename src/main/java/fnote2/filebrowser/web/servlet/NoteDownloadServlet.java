package fnote2.filebrowser.web.servlet;

import fnote2.common.util.BreakException;
import fnote2.common.PathService;
import fnote2.common.web.SpringContextHolder;
import fnote2.user.domain.entity.LoginUser;
import fnote2.user.domain.service.LoginService;
import fnote2.web.common.FlyWebUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Path;

/**
 * @author dozr83
 */
public class NoteDownloadServlet extends DownloadServlet {
    @Override
    protected Path getDiskRootPath(HttpServletRequest request, HttpServletResponse response) throws IOException, BreakException {
        LoginService loginService = SpringContextHolder.getBean("loginService");
        PathService pathService = SpringContextHolder.getBean("pathService");
        LoginUser loginUser = loginService.getLoginUserByCookieCheckedSession(request);
        if (null == loginUser) {
            FlyWebUtil.sendRedirectMsg(response, "未授权用户不可访问!");
            throw new BreakException("未授权用户不可访问");
        }
        if (loginUser.isAdmin()) {
            return Path.of(System.getProperty("user.home"));
        }
        return pathService.getUserDir(loginUser.pin());
    }
}
