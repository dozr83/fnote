package fnote2.web.controller;

import fnote2.tree.TreeFactory;
import fnote2.common.http.FetchSend;
import fnote2.common.util.MailUtil2;
import fnote2.common.util.ExceptionUtil;
import fnote2.common.PathService;
import fnote2.domain.config.ClientConfig;
import fnote2.domain.config.FlyContext;
import fnote2.domain.config.FlyContextFacade;
import fnote2.domain.config.PageConfigUtil;
import fnote2.user.domain.entity.LoginUser;
import fnote2.user.domain.entity.UserConfig;
import fnote2.user.domain.entity.UserInfo;
import fnote2.user.domain.infrastructure.UserRepository;
import fnote2.user.domain.service.LoginService;
import fnote2.user.domain.service.UserService;
import fnote2.web.common.FlyWebUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 博客分类控制器
 *
 * @author dozr83
 */
@Controller
@RequestMapping("/userConfig")
public class UserConfigController extends MenuController {
    static final Logger log = LoggerFactory.getLogger(UserConfigController.class);
    @Resource
    private UserRepository userRepository;
    @Resource
    private UserService userService;
    @Resource
    private LoginService loginService;
    @Resource
    private FlyContextFacade flyContextFacade;
    @Resource
    private MailUtil2 mailUtil;
    @Resource
    private TreeFactory treeFactory;
    @Resource
    private PathService pathService;


    @RequestMapping(value = "toPersonalSet")
    public String toPersonalSet(HttpServletRequest req, HttpServletResponse resp, ModelMap context) throws  IOException {
        FlyContext flyContext = flyContextFacade.getFlyContext(req, resp);
        if (null == flyContext.getLoginUser()) {
            FlyWebUtil.sendRedirectMsg(resp, "guest can't config info");
            return null;
        }
        //加载用户全局配置信息，所有浏览器都有效
        context.put("userInfo", userRepository.getUserinfo(flyContext.getPin()));
        context.put("backAddr", "/downloadOpen?flyClientToken=testToken");
        context.put("menu", getMenu(req, flyContext));
        return "fu/config/toPersonalSet";
    }

    @RequestMapping(value = "updatePersonalSet")
    public String updatePersonalSet(UserConfig userConfig, HttpServletRequest req, HttpServletResponse resp, ModelMap context) throws  IOException {
        FlyContext flyContext = flyContextFacade.getFlyContext(req, resp);
        if (null == flyContext.getLoginUser()) {
            FlyWebUtil.sendRedirectMsg(resp, "guest can't updateConfig info");
            return null;
        }
        Map<String, String> extMap = new HashMap<>();
        extMap.put(UserInfo.EXT_ZIPPWD, req.getParameter("zipPwd"));
        extMap.put(UserInfo.EXT_AJAXSAVE, req.getParameter("ajaxSave"));
        userService.updateUserConfig(flyContext.getPin(), userConfig, extMap);
        return "redirect:/userConfig/toPersonalSet";
    }

    @RequestMapping(value = "toBrowserSet")
    public String toBrowserSet(HttpServletRequest req, HttpServletResponse resp, ModelMap context) throws  IOException {
        FlyContext flyContext = flyContextFacade.getFlyContext(req, resp);
        if (null == flyContext.getLoginUser()) {
            FlyWebUtil.sendRedirectMsg(resp, "guest can't config info");
            return null;
        }

        try {
            List<String> selectDirs = new ArrayList<>();
            selectDirs.add(pathService.getUserDir(flyContext.getPin()).toString());
            context.put("selectDirs", selectDirs);
            context.put("clientConfig", flyContext.getClientConfig());
            context.put("flyContext", flyContext);
            context.put("menu", getMenu(req, flyContext));
        } catch (Exception e) {
            log.error("err", e);
        }
        return "fu/config/toBrowserSet";
    }

    @RequestMapping(value = "updateBrowserSet")
    public String updateBrowserSet(ClientConfig clientConfig, HttpServletRequest req, HttpServletResponse resp, ModelMap context) throws  IOException {
        FlyContext flyContext = flyContextFacade.getFlyContext(req, resp);
        if (null == flyContext.getLoginUser()) {
            FlyWebUtil.sendRedirectMsg(resp, "guest can't updateConfig info");
            return null;
        }


        //设置选择值
        String[] showFolders = req.getParameterValues("showFolder");
        if (showFolders != null && showFolders.length > 0) {
            clientConfig.setShowFolderList(List.of(showFolders));
        }
        PageConfigUtil.saveClientConfig(req, resp, clientConfig);
        // 不再 redirect：WKWebView 会丢弃 302 响应中的 Set-Cookie，改为直接返回页面
        String view = toBrowserSet(req, resp, context);
        // toBrowserSet 里放的是 flyContext 从旧 cookie 读到的配置，覆盖为刚保存的新值
        context.put("clientConfig", clientConfig);
        return view;
    }

    /**
     * 发送动态密码
     */
    @RequestMapping(value = "viewPass")
    public void viewPass(HttpServletRequest req, HttpServletResponse resp, ModelMap context) {
        FetchSend ajaxSend = () -> {
            return ExceptionUtil.wrapperRuntimeR(() -> {
                LoginUser loginUser = loginService.getLoginUserByCookieCheckedSession(req);
                if (null == loginUser) {
                    FlyWebUtil.sendRedirectMsg(resp, "guest can't config info");
                    return null;
                }

                //加载用户全局配置信息，所有浏览器都有效
                UserConfig userConfig = ExceptionUtil.wrapperRuntimeR(() -> userService.getUserinfo(loginUser.pin()).getUserConfig());
                mailUtil.sendMail("查看密码：", "(" + userConfig.getMima() + ")", null, userConfig.getEmail());
                return "已经发送邮箱";
            });
        };
        ajaxSend.doAjax(req, resp);
    }


    /**
     * 异步写是否全屏幕的cookies
     */
    @RequestMapping(value = "writeFullScreenReverseCookies")
    public void writeFullScreenReverseCookies(HttpServletRequest req,
                                              HttpServletResponse resp, ModelMap context) throws  IOException {
        //权限判定
        FlyContext flyContext = flyContextFacade.getFlyContext(req, resp);
        if (null == flyContext.getLoginUser()) {
            FlyWebUtil.sendRedirectMsg(resp, "guest can't toAddMdArticle");
            return;
        }
        PrintWriter writer = null;
        resp.setCharacterEncoding("utf-8");
        resp.setContentType("text/html; charset=utf-8");
        boolean ajax = "XMLHttpRequest".equals(req.getHeader("X-Requested-With"));
        if (!ajax) {
            return;
        }
        try {
            writer = resp.getWriter();
        } catch (Exception e) {
        }

        ClientConfig clientConfig = flyContext.getClientConfig();
        clientConfig.setFullScreen(clientConfig.isFullScreenReverse());
        PageConfigUtil.saveClientConfig(req, resp, clientConfig);

        writer.write("" + clientConfig.isFullScreen());
        writer.close();

    }

    public void setMailUtil(MailUtil2 mailUtil) {
        this.mailUtil = mailUtil;
    }
}
