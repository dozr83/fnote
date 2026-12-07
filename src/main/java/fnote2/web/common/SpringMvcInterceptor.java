package fnote2.web.common;

import fnote2.article.web.controller.PicCache;
import fnote2.common.cache.LimitRate;
import fnote2.common.http.WebUtil;
import fnote2.common.util.BroserUtil;
import fnote2.common.util.DateUtil;
import fnote2.common.util.RepositoryException;
import fnote2.domain.config.FlyContext;
import fnote2.domain.config.FlyContextFacade;
import fnote2.filebrowser.web.controller.FlyUtil;
import fnote2.user.domain.entity.LoginUser;
import fnote2.user.domain.entity.UserConfig;
import fnote2.user.domain.entity.UserInfo;
import fnote2.user.domain.infrastructure.UserRepository;
import fnote2.user.domain.service.DeployService;
import fnote2.user.domain.service.LoginService;
import fnote2.user.domain.service.LoginService.LoginConfig;
import fnote2.user.web.filter.NoteLoginFilter;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringEscapeUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.annotation.Resource;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 登录拦截以及一些页面公共功能
 *
 * @author dozr83
 */
public class SpringMvcInterceptor implements HandlerInterceptor {
    private final static Log log = LogFactory.getLog(SpringMvcInterceptor.class);
    @Resource
    private UserRepository userRepository;
    @Resource
    private FlyContextFacade flyContextFacade;
    @Resource
    private LoginService loginService;
    @Resource
    private LoginConfig loginConfig;
    @Resource
    private LimitRate loginLimitRate;
    @Resource
    private DeployService deployService;

    /**
     * 登录拦截（原 web.xml 注册的 NoteLoginFilter 逻辑迁移至此：
     * jar 形态内嵌 Tomcat 不解析 web.xml，Filter 不生效；war 形态 Filter 先行拦截，被拦请求到不了本方法，两套共存不冲突）
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // war 形态 Filter 默认仅拦截 REQUEST 派发（FORWARD/ERROR 不触发），拦截器保持一致：
        // 避免 /viewFile forward 重复计限流、/error 错误派发被误重定向
        if (request.getDispatcherType() != DispatcherType.REQUEST) {
            return true;
        }
        //如果站点未初始化，跳转初始化的页面（原 NoteLoginFilter.beforeBeforeFilter）
        try {
            if (!deployService.isSiteInit()) {
                if (!request.getRequestURI().startsWith("/deploy/")) {
                    response.sendRedirect("/deploy/toInit.do");
                    return false;
                }
            }
        } catch (RepositoryException e) {
            FlyWebUtil.sendRedirectMsg(response, e.getMessage());
            return false;
        }

        // 得到登录用户，并设置到Request域，可以全局使用
        LoginUser loginUser = loginService.getLoginUserByCookieCheckedSession(request);
        if (null != loginUser) {
            request.setAttribute("loginUser", loginUser);
            request.setAttribute("pin", loginUser.pin());
        }

        //限流防刷
        if (loginLimitRate.isHotLimit("visitSite")) {
            FlyWebUtil.sendRedirectMsg(response, "too fast");
            return false;
        }

        var reqURI = URLDecoder.decode(request.getRequestURI(), StandardCharsets.UTF_8);
        /**不需要权限验证的页面，比如网站入口，直接放行*/
        for (var noNeedLoginUrl : loginConfig.getNeverNoNeedLoginUrls()) {
            if (StringUtils.isNotBlank(noNeedLoginUrl) && reqURI.startsWith(noNeedLoginUrl)) {
                return true;
            }
        }

        //未登录跳转登录页面
        if (null == loginUser) {
            var currentUrl = NoteLoginFilter.getCurrentUrl(request, loginConfig.getCharsetName());
            String loginUrlStrBuilder = WebUtil.getDomainUrl(request) +
                    loginConfig.getLoginUrl() +
                    URLEncoder.encode(currentUrl, loginConfig.getCharsetName()) +
                    "&fullScreen=true";
            response.sendRedirect(loginUrlStrBuilder);
            return false;
        }

        //以下为已登录用户的图片路径 rewrite（原 NoteLoginFilter.afterFilter 后半段）
        if (reqURI.startsWith("/article/pic/")) {
            String rewriteUrl = "/viewFile?relativePath=" + reqURI.replaceAll("/article/", "");
            request.getRequestDispatcher(rewriteUrl).forward(request, response);
            log.info("article-pic-redirect--- " + rewriteUrl);
            return false;
        }
        if (reqURI.startsWith("/articleMaintain/pic/")) {
            String rewriteUrl = "/viewFile?absolutePath=" + PicCache.getAbsPath(reqURI.replaceAll("/articleMaintain/", ""));
            request.getRequestDispatcher(rewriteUrl).forward(request, response);
            log.info("articleMaintain-pic-redirect--- " + rewriteUrl);
            return false;
        }
        // 用户挂接Doc，pic 绝对路径
        if (reqURI.startsWith("/") && reqURI.contains("/pic/") && Files.exists(Path.of(reqURI))) {
            String rewriteUrl = "/viewFile?absolutePath=" + reqURI;
            request.getRequestDispatcher(rewriteUrl).forward(request, response);
            log.info("contains-pic-redirect--- " + rewriteUrl);
            return false;
        }
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
                           ModelAndView modelAndView) throws Exception {
        if (null == modelAndView)
            return;
        setViewTools(modelAndView);
        var flyContext = flyContextFacade.getFlyContext(request, response);
        setPageConfig(modelAndView, flyContext);

        if (null != flyContext.getLoginUser())
            loadingOftenUseData(modelAndView, flyContext);
    }

    private void loadingOftenUseData(ModelAndView modelAndView, FlyContext flyContext) {
    }

    private void setPageConfig(ModelAndView modelAndView, FlyContext flyContext)  {

        if (null != flyContext.getLoginUser()) {
            var userInfo = (UserInfo) userRepository.getUserinfo(flyContext.getPin());
            UserConfig userConfig = null == userInfo ? UserConfig.getDefaultUserConfig(userRepository.getDefaultUserArticlePwd()) : userInfo.getUserConfig();
            modelAndView.addObject("userPageConfig", new UserPageConfig(userConfig.title, userConfig.homePage));
            modelAndView.addObject("userInfo", userInfo);
        }
        modelAndView.addObject("pageConfig", flyContext.getRequestConfig());
        modelAndView.addObject("clientConfig", flyContext.getClientConfig());
        modelAndView.addObject("flyContext", flyContext);
    }

    private void setViewTools(ModelAndView modelAndView) {
        modelAndView.addObject("dateFormatUtils", new DateUtil());
        modelAndView.addObject("stringUtils", new StringUtils());
        modelAndView.addObject("stringEscapeUtils", new StringEscapeUtils());
        modelAndView.addObject("fileUtils", new FileUtils());
        modelAndView.addObject("urlEncoder", new URLEncoderBean());
        modelAndView.addObject("broserUtil", new BroserUtil());
        modelAndView.addObject("FlyUtil", new FlyUtil());
    }

    public record UserPageConfig(String title, String homePage) {
    }

    public static class URLEncoderBean {
        public String encode(String s) {
            if (StringUtils.isEmpty(s)) {
                return s;
            }
            return URLEncoder.encode(s, StandardCharsets.UTF_8);
        }
    }

}