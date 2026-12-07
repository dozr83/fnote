package fnote2.web.controller;

import fnote2.domain.config.FlyContext;
import fnote2.domain.config.FlyContextFacade;
import fnote2.web.common.FlyWebUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 配置管理：按 key 查看和编辑 config 表（管理员权限）。
 * 页面顶部下拉选择 profile/key，选中后编辑该条 value 并单条保存。
 * @author dozr83
 */
@Controller
@RequestMapping("/config")
public class ConfigController {

    @Resource
    private FlyContextFacade flyContextFacade;

    /**
     * 原“检查运行环境”页（老实现已丢失，空跑：仅渲染 env.ftl）。
     */
    @GetMapping("/info")
    public String info(HttpServletRequest req, HttpServletResponse resp, ModelMap model) throws Exception {
        FlyContext flyContext = flyContextFacade.getFlyContext(req, resp);
        if (!flyContext.isAdmin()) {
            return FlyWebUtil.getSendRedirectMsgPageSpringMvc("无权限访问");
        }
        return "fu/config/env";
    }
}
