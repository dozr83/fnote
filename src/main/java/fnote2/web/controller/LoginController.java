package fnote2.web.controller;

import fnote2.common.http.CookiesUtil;
import fnote2.common.http.WebUtil;
import fnote2.common.http.FetchSend;
import fnote2.common.util.ExceptionUtil;
import fnote2.common.util.HtmlEscape;
import fnote2.user.domain.entity.LoginResultEnum;
import fnote2.user.domain.entity.LoginUser;
import fnote2.user.domain.entity.UserInfo;
import fnote2.user.domain.infrastructure.UserRepository;
import fnote2.user.domain.service.LoginService;
import fnote2.web.common.FlyWebUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 登录控制器
 *
 * @author dozr83
 */
@Controller
@RequestMapping("/login")
public class LoginController {
    private static final Log log = LogFactory.getLog(LoginController.class);
    public static final String RETURN_URL = "ReturnUrl";
    @Resource
    private LoginService loginService;
    @Resource
    private UserRepository userRepository;

    /**
     * 博客所有者管理登录
     */
    @RequestMapping(value = "login")
    public String login(UserInfo user, HttpServletRequest req, HttpServletResponse resp, ModelMap context) throws Exception {
        // 执行登录
        LoginResultEnum logionResult = loginService.login(user.getPin(), user.getPassword(), WebUtil.getIp(req));
        log.debug("login:" + user.getPin() + " logionResult" + logionResult.viewMsg);

        // 如果失败提示失败信息
        if (!logionResult.isSuccess()) {
            return FlyWebUtil.getSendRedirectMsgPageSpringMvc(logionResult.viewMsg);
        }
        //合并多用户loginUser
        LoginUser loginUser = loginService.getLoginUserByCookieCheckedSession(req);
        if (null != loginUser) {
            loginUser.addLoginUser(logionResult.loginUser);
        } else {
            loginUser = logionResult.loginUser;
        }
        // 登录成功写cookies
        loginService.addLoginCookies(req, resp, loginUser);


        // 跳转成功页，写returnUrl用于登录后的跳转，跳转登录页之前写入
        String returnUrl = CookiesUtil.getCookieValue(req, RETURN_URL);
        if (StringUtils.isBlank(returnUrl)) {
            returnUrl = WebUtil.getDomainUrl(req);
        }
        // 删除cookies中的returnUrl
        CookiesUtil.clearCookie(req, resp, RETURN_URL);


        //跳转returnUrl
//        flyWebUtil.sendRedirect(resp, returnUrl);
        //统一跳转主页（卡片页）
        return "redirect:/";
    }

    /**
     * 博客所有者管理登录
     */
    @RequestMapping(value = "switchUser")
    public String switchUser(HttpServletRequest req, HttpServletResponse resp, ModelMap context) throws Exception {
        //合并多用户loginUser
        LoginUser loginUser = loginService.getLoginUserByCookieCheckedSession(req);
        if (null != loginUser) {
            loginUser.switchUser();
            // 登录成功写cookies
            loginService.addLoginCookies(req, resp, loginUser);
        }
        return "redirect:/";
    }

    /**
     * 注销
     */
    @RequestMapping(value = "loginOut")
    public String loginOut(UserInfo user, HttpServletRequest req, HttpServletResponse resp, ModelMap context) {
        loginService.loginOut(user, req, resp);
        return "redirect:/login/toLogin";
    }


    /**
     * 跳转到登录页
     */
    @RequestMapping(value = "toLogin")
    public String toLogin(Long id, HttpServletRequest req, HttpServletResponse resp, ModelMap context) {
        //把来源url写入cookies中，登录成功后跳转回去
        String returnUrlHtml = req.getParameter(RETURN_URL);
        if (StringUtils.isNotEmpty(returnUrlHtml)) {
            String returnUrl = HtmlEscape.escape(returnUrlHtml);
            CookiesUtil.addCookie(resp, RETURN_URL, returnUrl, 10000000, false);
        }
        return "fu/login/login";
    }


    /**
     * 发送动态密码
     */
    @RequestMapping(value = "sendDynPwd")
    public void sendDynPwd(UserInfo user, HttpServletRequest req, HttpServletResponse resp, ModelMap context) {
        FetchSend ajaxSend = () -> {
            return ExceptionUtil.wrapperRuntimeR(() -> {
                if (StringUtils.isBlank(user.getPin()))
                    return "pin is empty";
                loginService.addDynPwd(user.getPin(), WebUtil.getIp(req));
                return "发送成功";
            });
        };
        ajaxSend.doAjax(req, resp);
    }

    /**
     * 获取动态密码（调试用）
     */
    @RequestMapping(value = "getDynPwd")
    public void getDynPwd(UserInfo user, HttpServletRequest req, HttpServletResponse resp, ModelMap context) {
        FetchSend ajaxSend = () -> {
            return ExceptionUtil.wrapperRuntimeR(() -> {
                if (StringUtils.isBlank(user.getPin()))
                    return "pin is empty";
                return loginService.getDynPwd(user.getPin());
            });
        };
        ajaxSend.doAjax(req, resp);
    }

    /**
     * 发送动态密码
     */
    @RequestMapping(value = "testSendDynPwd")
    public void testSendDynPwd(UserInfo user, HttpServletRequest req, HttpServletResponse resp, ModelMap context) {
        FetchSend ajaxSend = () -> {
            return "发送成功";
        };
        ajaxSend.doAjax(req, resp);
    }

}
