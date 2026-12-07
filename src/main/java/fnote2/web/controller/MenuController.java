package fnote2.web.controller;

import fnote2.common.http.WebUtil;
import fnote2.menu.Menu;
import fnote2.menu.MenuService;
import fnote2.domain.config.FlyContext;
import fnote2.domain.config.FlyContextFacade;
import fnote2.user.domain.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.ModelMap;

// 只改这一个包名
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 博客查看控制器
 *
 * @author dozr83
 */
//@Controller
//@RequestMapping("/menu")
public class MenuController {
    static final Logger log = LoggerFactory.getLogger(MenuController.class);
    @Resource
    private FlyContextFacade flyContextFacade;

    @Resource
    private MenuService menuService;
    public void setMenu(HttpServletRequest req, ModelMap context, FlyContext flyContext) {
        context.put("menu", getMenu(req, flyContext));
    }

//    @RequestMapping(value = "menuJson")
//    @ResponseBody
    public Menu menuJson(HttpServletRequest req, HttpServletResponse resp, ModelMap context)  {
        try {
            log.debug("MenuController--menuJson");
            var flyContext = flyContextFacade.getFlyContext(req, resp);
            return this.getMenu(req, flyContext);
        } catch (Exception e) {
            log.error("menuJson Error", e);
            throw new RuntimeException(e);
        }
    }

    public Menu getMenu(HttpServletRequest req, FlyContext flyContext) {
        MenuService.MenuContext menuContext = new MenuService.MenuContext();
        menuContext.setExtStringValue("isLogin", flyContext.isLogin());

        menuContext.setExtStringValue("workPath", flyContext.getClientConfig().getWorkPath());

        menuContext.setExtStringValue("isPC", flyContext.getRequestConfig().isPc());
        menuContext.setExtStringValue("role", UserService.getRoles(flyContext.getPin()));

        //读取配置化的变量，比如noteFileStr，放入菜单上下文中
        for (String contextVariable : menuService.getContextVariables()) {
            String pValue = WebUtil.getParameterStr(req, contextVariable);
            if (null != pValue) {
                menuContext.setExtStringValue(contextVariable, URLEncoder.encode(pValue, StandardCharsets.UTF_8));
            } else {
                menuContext.setExtStringValue(contextVariable, null);
            }

        }
        Menu menu = menuService.getMenu(menuContext);
        return menu;
    }

}