package fnote2.web.controller;

import fnote2.common.http.WebUtil;
import fnote2.domain.config.FlyContext;
import fnote2.domain.config.FlyContextFacade;
import fnote2.web.common.FlyWebUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 原 webapp/jsp 运维工具页迁移（FreeMarker）。
 * 原后台服务（GitService/DirCompareService/FileUpload）不在本项目，先空跑：仅渲染页面与回显参数。
 * @author dozr83
 */
@Controller
@RequestMapping("/ops")
public class OpsController extends MenuController {

    @Resource
    private FlyContextFacade flyContextFacade;

    /**
     * 统一管理员校验 + 菜单 + 视图。
     */
    private String adminPage(HttpServletRequest req, HttpServletResponse resp, ModelMap context, String view) {
        FlyContext flyContext = flyContextFacade.getFlyContext(req, resp);
        if (!flyContext.isAdmin()) {
            return FlyWebUtil.getSendRedirectMsgPageSpringMvc("无权限访问");
        }
        context.put("menu", getMenu(req, flyContext));
        return view;
    }

    /**
     * 原 jsp/check.jsp 检查文件夹差异。
     */
    @RequestMapping("checkDirDiff")
    public String checkDirDiff(HttpServletRequest req, HttpServletResponse resp, ModelMap context) {
        context.put("leftDirInput", WebUtil.getParameterStr(req, "leftDirInput"));
        context.put("rightDirInput", WebUtil.getParameterStr(req, "rightDirInput"));
        return adminPage(req, resp, context, "fu/ops/checkDirDiff");
    }

    /**
     * 原 jsp/checkVersion.jsp 输出文件清单。
     */
    @RequestMapping("checkVersion")
    public String checkVersion(HttpServletRequest req, HttpServletResponse resp, ModelMap context) {
        context.put("leftDirInput", WebUtil.getParameterStr(req, "leftDirInput"));
        context.put("rightDirInput", WebUtil.getParameterStr(req, "rightDirInput"));
        return adminPage(req, resp, context, "fu/ops/checkVersion");
    }

    /**
     * 原 jsp/checkDirVersion.jsp 检查文件清单。
     */
    @RequestMapping("checkDirVersion")
    public String checkDirVersion(HttpServletRequest req, HttpServletResponse resp, ModelMap context) {
        context.put("checkDir", WebUtil.getParameterStr(req, "checkDir"));
        context.put("inputStr", WebUtil.getParameterStr(req, "inputStr"));
        return adminPage(req, resp, context, "fu/ops/checkDirVersion");
    }

    /**
     * 原 jsp/git.jsp Git 命令。
     */
    @RequestMapping("git")
    public String git(HttpServletRequest req, HttpServletResponse resp, ModelMap context) {
        context.put("git", WebUtil.getParameterStr(req, "git"));
        return adminPage(req, resp, context, "fu/ops/git");
    }

    /**
     * 原 jsp/filesupload.jsp 上传备份文件。
     */
    @RequestMapping("filesupload")
    public String filesupload(HttpServletRequest req, HttpServletResponse resp, ModelMap context) {
        return adminPage(req, resp, context, "fu/ops/filesupload");
    }
}
