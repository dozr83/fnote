package fnote2.deploy.controller;

import fnote2.common.util.FlyPreconditions;
import fnote2.domain.config.FlyContext;
import fnote2.domain.config.FlyContextFacade;
import fnote2.user.domain.service.DeployService;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 部署控制器
 *
 * @author dozr83
 */
@Controller
@RequestMapping("/deploy")
public class DeployController {
    private static final Logger log = LoggerFactory.getLogger(DeployController.class);
    @Resource
    private DeployService deployService;
    @Resource
    private FlyContextFacade flyContextFacade;

    @RequestMapping(value = "toInit")
    public String toInit(HttpServletRequest req, HttpServletResponse resp, ModelMap context) {
        //如果已经初始化要求必须登录
        if (deployService.isSiteInit()) {
            FlyContext flyContext = flyContextFacade.getFlyContext(req, resp);
            if (!flyContext.isLogin())
                return "redirect:/article/list?buId=lastEdit";
        }
        context.put("email", deployService.getAdminEmail());
//        context.put("defaultCryptPwd", FlyConfig.defaultCryptPwd);
        return "fu/deploy/init";
    }

    @RequestMapping(value = "installFlySite")
    public String installFlySite(HttpServletRequest req, HttpServletResponse resp, ModelMap context) throws IOException {
        //如果已经初始化要求必须登录
        if (deployService.isSiteInit()) {
            FlyContext flyContext = flyContextFacade.getFlyContext(req, resp);
            FlyPreconditions.requireNotEmpty(flyContext.getLoginUser(), "guest can't  installFlySite");
        }
        deployService.installFlySite(req.getParameter("email"));
        return "redirect:/deploy/toInit";
    }


}
