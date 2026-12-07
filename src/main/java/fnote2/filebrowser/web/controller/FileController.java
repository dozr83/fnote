package fnote2.filebrowser.web.controller;

import fnote2.common.http.FileDown;
import fnote2.common.PathService;
import fnote2.user.domain.entity.LoginUser;
import fnote2.user.domain.service.LoginService;
import fnote2.web.common.FlyWebUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * 文件查看与下载（原 web.xml 注册的 NoteViewFileServlet / NoteDownloadServlet 迁移至此：
 * jar 形态内嵌 Tomcat 不解析 web.xml，Servlet 不生效）
 * @author dozr83
 */
@Controller
public class FileController {
    private final static Log log = LogFactory.getLog(FileController.class);

    @Resource
    private LoginService loginService;
    @Resource
    private PathService pathService;

    /**
     * 显示图片或文件（原 NoteViewFileServlet）
     */
    @GetMapping("/viewFile")
    public void viewFile(HttpServletRequest request, HttpServletResponse response) throws IOException {
        LoginUser loginUser = loginService.getLoginUserByCookieCheckedSession(request);
        String absolutePath = request.getParameter("absolutePath");
        final String relativePath = request.getParameter("relativePath") != null ? request.getParameter("relativePath").trim() : null;

        if (null != loginUser) {
            /**绝对路径*/
            if (StringUtils.isNotBlank(absolutePath)) {
                absolutePath = absolutePath.trim();
                log.debug("absolutePath:" + URLDecoder.decode(absolutePath, StandardCharsets.UTF_8));
                FileDown.viewFile(response, Path.of(absolutePath).toFile());
            }
            /**相对路径*/
            if (StringUtils.isNotBlank(relativePath)) {
                log.debug("relativePath:" + URLDecoder.decode(relativePath, StandardCharsets.UTF_8));
                Path filePath = Optional.of(pathService.getUserDir(loginUser.pin()))
                        .map(path -> path.resolve(URLDecoder.decode(relativePath, StandardCharsets.UTF_8)))
                        .filter(path -> Files.exists(path)).get();
                FileDown.viewFile(response, filePath.toFile());
            }
        }
    }

    /**
     * 下载文件（原 NoteDownloadServlet）
     */
    @GetMapping("/download")
    public void download(HttpServletRequest request, HttpServletResponse response) throws IOException {
        LoginUser loginUser = loginService.getLoginUserByCookieCheckedSession(request);
        if (null == loginUser) {
            FlyWebUtil.sendRedirectMsg(response, "未授权用户不可访问!");
            return;
        }
        Path diskRoot;
        if (loginUser.isAdmin()) {
            diskRoot = Path.of(System.getProperty("user.home"));
        } else {
            diskRoot = pathService.getUserDir(loginUser.pin());
        }
        String relativePath = request.getParameter("relativePath");
        if (StringUtils.isBlank(relativePath)) {
            return;
        }
        relativePath = relativePath.replaceAll(" ", "");
        Path filePath = diskRoot.resolve(relativePath);
        FileDown.downFileToResponse(response, filePath.toFile());
    }
}
