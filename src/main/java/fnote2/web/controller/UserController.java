package fnote2.web.controller;

import fnote2.common.http.WebUtil;
import fnote2.common.util.FlyPreconditions;
import fnote2.domain.config.FlyContext;
import fnote2.domain.config.FlyContextFacade;
import fnote2.user.domain.entity.AlterUserParam;
import fnote2.user.domain.infrastructure.UserRepository;
import fnote2.user.domain.service.LoginService;
import fnote2.user.domain.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 用户管理
 *
 * @author dozr83
 */
@Controller
@RequestMapping("/user")
public class UserController extends MenuController {
    @Resource
    private UserRepository userRepository;
    @Resource
    private UserService userService;
    @Resource
    private LoginService loginService;
    @Resource
    private FlyContextFacade flyContextFacade;

    @RequestMapping(value = "listUser")
    public String listUser(HttpServletRequest req, HttpServletResponse resp, ModelMap context)  {
        FlyContext flyContext = flyContextFacade.getFlyContext(req, resp);
        FlyPreconditions.checkStateTrue(flyContext.isAdmin(), "only Admin can manage user");
        context.put("menu", getMenu(req, flyContext));
        context.put("users", userRepository.findAllUserInfo());
        return "fu/user/listUser";
    }

    @RequestMapping(value = "addOrEditUser")
    public String addOrEditUser(AlterUserParam userInfoParam, HttpServletRequest req, HttpServletResponse resp, ModelMap context) throws  IOException {
        FlyContext flyContext = flyContextFacade.getFlyContext(req, resp);
        FlyPreconditions.checkStateTrue(flyContext.isAdmin(), "only Admin can manage user");
        if ("add".equals(WebUtil.getParameterStr(req, "opration"))) {
            userService.regUser(userInfoParam.getPin(), userInfoParam.getEmail());
        } else {
            userService.updateEmail(userInfoParam.getPin(), userInfoParam.getEmail());
        }

        return "redirect:/user/listUser";
    }

}
