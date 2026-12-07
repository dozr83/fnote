package fnote2.web.controller;

import fnote2.menu.Menu;
import fnote2.menu.MenuService;
import fnote2.domain.config.FlyContext;
import fnote2.user.domain.service.UserService;
import fnote2.domain.config.FlyContextFacade;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.Map;

/**
 * 首页控制器：合并原 SiteMapController（站点地图）和 IndexController。
 * 根路径 "/" 展示卡片页（siteMap.html），"/index" 系列路径保留兼容。
 * @author dozr83
 */
@Controller
public class HomeController extends MenuController {

    @Autowired
    private MenuService menuService;
    @Resource
    private FlyContextFacade flyContextFacade;

    /**
     * 首页：卡片页（原 SiteMapController.index）
     */
    @GetMapping(value = {"", "/"})
    public String index(HttpServletRequest req, HttpServletResponse resp, ModelMap model) {
        FlyContext flyContext = flyContextFacade.getFlyContext(req, resp);
        String roles = UserService.getRoles(flyContext.getPin());
        // 首页卡片按角色分区：USER 区、ADMIN 区（用户拥有对应角色才出该区）
        if (roles.contains("USER")) {
            model.addAttribute("configMenuItems", menuItemsByRole("USER"));
        }
        if (roles.contains("ADMIN")) {
            model.addAttribute("adminMenuItems", menuItemsByRole("ADMIN"));
        }
        return "siteMap";
    }

    /** 按单一角色取 siteMap 卡片项 */
    private Object menuItemsByRole(String role) {
        Map<String, String> extMap = new HashMap<>();
        extMap.put("isLogin", "true");
        extMap.put("role", role);
        MenuService.MenuContext menuContext = new MenuService.MenuContext();
        menuContext.setExtMap(extMap);
        Menu menu = menuService.getMenu(menuContext);
        return menu.getMenuItems("siteMap");
    }

    /**
     * 老入口 /index/index：统一跳到首页（卡片页）
     */
    @RequestMapping(value = "/index/index")
    public String indexRedirect() {
        return "redirect:/";
    }

    /**
     * 网站地图（原 IndexController.webSiteMap）
     */
    @RequestMapping(value = "/index/webSiteMap")
    public String webSiteMap(HttpServletRequest req,
                             HttpServletResponse resp, ModelMap modelMap)  {
        FlyContext flyContext = flyContextFacade.getFlyContext(req, resp);
        setMenu(req, modelMap, flyContext);

        return "fu/menu/webSiteMap";
    }
}
