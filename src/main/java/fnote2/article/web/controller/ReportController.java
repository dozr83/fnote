package fnote2.article.web.controller;

import fnote2.application.analysis.SiteStatisticService;
import fnote2.domain.config.FlyContext;
import fnote2.domain.config.FlyContextFacade;
import fnote2.web.common.FlyWebUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 博客信息汇总管理
 *
 * @author dozr83
 */
@Controller
@RequestMapping("/report")
public class ReportController {
    private SiteStatisticService siteStatisticService;
    private FlyContextFacade flyContextFacade;

    /**
     * 备份博客页面 直接使用备份地址生成下载路径 生成备份文件 @see IkonwJob
     */
    @RequestMapping(value = "viewReport")
    public String viewReport(HttpServletRequest req, HttpServletResponse resp,
                             ModelMap modelMap) throws IOException {
        FlyContext flyContext = flyContextFacade.getFlyContext(req, resp);

        //只有管理员自己才可以备份博客，如果是浏览者或者未登录，不可访问
        if (null == flyContext.getLoginUser()) {
            FlyWebUtil.sendRedirectMsg(resp, "guest can't backBlogs");
            return null;
        }
        // 加入站点文件数量统计信息
        Long start = System.currentTimeMillis();
        modelMap.put("siteStatistic", siteStatisticService.getSiteStatistic(flyContext.getPin()));
        System.out.println("siteStatistic" + (System.currentTimeMillis() - start));

        start = System.currentTimeMillis();
        modelMap.put("articleSizeGram", siteStatisticService.getArticleSizeGram(flyContext.getPin()));
        System.out.println("articleSizeGram" + (System.currentTimeMillis() - start));

        start = System.currentTimeMillis();
        modelMap.put("articleYearGram", siteStatisticService.getArticleYearCreateGram(flyContext.getPin()));
        System.out.println("articleYearGram" + (System.currentTimeMillis() - start));

        start = System.currentTimeMillis();
        modelMap.put("articleYearModifyGram", siteStatisticService.getArticleYearModifyGram(flyContext.getPin()));
        System.out.println("articleYearModifyGram" + (System.currentTimeMillis() - start));

        start = System.currentTimeMillis();
        modelMap.put("articleLengthGram", siteStatisticService.getArticleLengthGram(flyContext, flyContext.getEncryptPwd()));
        System.out.println("articleLengthGram" + (System.currentTimeMillis() - start));

        start = System.currentTimeMillis();
        modelMap.put("maturityGram", siteStatisticService.getArticleMaturityGram(flyContext, flyContext.getEncryptPwd()));
        System.out.println("maturityGram" + (System.currentTimeMillis() - start));
        return "siteStatistic/report";
    }

    public void setSiteStatisticService(SiteStatisticService siteStatisticService) {
        this.siteStatisticService = siteStatisticService;
    }

    public void setFlyContextFacade(FlyContextFacade flyContextFacade) {
        this.flyContextFacade = flyContextFacade;
    }
}
