package fnote2.web.controller;

import fnote2.common.http.WebUtil;
import fnote2.domain.config.FlyContext;
import fnote2.domain.config.FlyContextFacade;
import fnote2.user.domain.service.BlackIpService;
import fnote2.user.domain.service.UserSessionService;
import fnote2.web.common.FlyWebUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * ip 黑名单与在线会话查看（管理员权限），替代原 jsp/ipBlackUser.jsp。
 * clear=true 时清除黑名单。
 * @author dozr83
 */
@Controller
@RequestMapping("/ipBlack")
public class IpBlackController extends MenuController {

    @Resource
    private FlyContextFacade flyContextFacade;
    @Resource
    private BlackIpService blackIpService;
    @Resource
    private UserSessionService userSessionService;

    @RequestMapping("list")
    public String list(HttpServletRequest req, HttpServletResponse resp, ModelMap context) {
        FlyContext flyContext = flyContextFacade.getFlyContext(req, resp);
        if (!flyContext.isAdmin()) {
            return FlyWebUtil.getSendRedirectMsgPageSpringMvc("无权限访问");
        }
        if (StringUtils.isNotBlank(WebUtil.getParameterStr(req, "clear"))) {
            blackIpService.clearBlackIP();
            context.put("cleared", true);
        }
        context.put("menu", getMenu(req, flyContext));
        context.put("blackIps", blackIpService.getAllLoginFailIps());
        context.put("userSessions", userSessionService.getUserSessions());
        return "fu/ipBlack/list";
    }
}
