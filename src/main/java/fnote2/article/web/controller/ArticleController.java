package fnote2.article.web.controller;

import fnote2.common.util.RepositoryException;
import fnote2.domain.consts.FlyConst;
import fnote2.domain.entity.ArticleAuthEnum;
import fnote2.domain.entity.CplArticle;
import fnote2.tree.entity.TreeNode;
import fnote2.domain.extension.query.ArticleQueryParam;
import fnote2.domain.extension.query.QueryBuilder;
import fnote2.application.git.GitUtil;
import fnote2.common.http.WebUtil;
import fnote2.common.util.RandomUtil;
import fnote2.applicaion.service.TreeCache;
import fnote2.application.manual.ManualService;
import fnote2.article.query.ArticleQuery;
import fnote2.article.maintain.DraftService;
import fnote2.article.share.AuthShareService;
import fnote2.domain.config.FlyContext;
import fnote2.domain.config.FlyConfig;
import fnote2.domain.config.FlyContextFacade;
import fnote2.tree.TreeFactory;
import fnote2.tree.TreeRenderAdapter;
import fnote2.domain.view.ArticleViewQuery;
import fnote2.domain.view.ArticleView4List;
import fnote2.domain.view.ArticleView;
import fnote2.domain.view.ArticleInfoVo;
import fnote2.user.domain.entity.IdPin;
import fnote2.user.domain.service.UserService;
import fnote2.web.controller.ArticleMenuService;
import fnote2.web.controller.MenuController;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.File;
import java.io.PrintWriter;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static fnote2.web.common.FlyWebUtil.SMVC_REDIRECT_URL;

/**
 * 博客查看控制器
 *
 * @author dozr83
 */
@Controller
@RequestMapping("/article")
public class ArticleController extends MenuController {
    private static final Logger log = LoggerFactory.getLogger(ArticleController.class);
    @Resource
    private ArticleQuery articleQuery;
    @Resource
    private ArticleViewQuery articleViewQuery;
    @Resource
    private ManualService manual;
    @Resource
    private UserService userService;
    @Resource
    private AuthShareService authShareService;
    @Resource
    private FlyContextFacade flyContextFacade;
    @Resource
    private TreeFactory treeFactory;
    @Resource
    private TreeRenderAdapter treeRenderAdapter;

    private static String tokenName = "mima";
    @GetMapping(value = "test")
    public String test(HttpServletRequest req, HttpServletResponse resp, ModelMap context) {
        return "test";
    }

    /**
     * 查看最近修改的博客列表
     */
    @GetMapping(value = "list")
    public String list(HttpServletRequest req, HttpServletResponse resp, ModelMap context) {
        try {
            /**获取入参**/
            String buId = req.getParameter("buId");
            String title = req.getParameter("title");
            String rootPath = req.getParameter("rootPath");
            Integer maturity = WebUtil.getParameterInt(req, "maturity", null);

            /** 网站地图隐藏入口，并且输入为空，跳转网站地图页面 */
            if (FlyConst.SCENE_GLOBAL_SEARCH.equals(buId)
                    && StringUtils.isBlank(title)) {
                return "redirect:/index/webSiteMap";
            }

            /** 构造文章查询参数 */
            FlyContext flyContext = flyContextFacade.getFlyContext(req, resp);
            ArticleQueryParam queryParam = QueryBuilder.newBuilder()
                    .flyContext(flyContext)
                    .buId(buId)
                    .rootPath(rootPath)
                    .showMaturity(maturity)
                    .searchTitle(title)
                    .buildArticleQuery();


            /** 文章列表查询 */
            List<ArticleView4List> list = articleQuery.queryShortArticleViews(queryParam);
            context.put("list", list);

            /**导航树*/
            List<TreeNode> treeNodes = TreeCache.getTreeNodes(flyContext.getPin());
            if (null == treeNodes) {
                log.info("treeNodes get from File");
                treeNodes = treeFactory.getTreeNodes4Articles(flyContext);
                TreeCache.putTreeNodes(flyContext.getPin(), treeNodes);
            } else {
                log.info("treeNodes get from cache");
            }
            context.put("treeScript", treeRenderAdapter.render(treeNodes));

            /**设置用户当前工作空间*/
            flyContext.setCurrentWorkRootPath(rootPath);

            /** 设置回传参数 */
            context.put("buId", buId);
            context.put("title", title);
            context.put("currLocation", "lastEditArticles");
            setMenu(req, context, flyContext);


            return "article/articleList";
        } catch (RepositoryException e) {
            e.printStackTrace();
            return "article/articleList";
        }
    }

    @GetMapping(value = "genPdf.do")
    public String genPdf(HttpServletRequest req, HttpServletResponse resp, ModelMap context) {
        /**获取入参**/
        String buId = req.getParameter("buId");
        String title = req.getParameter("title");
        String rootPath = req.getParameter("rootPath");
        Integer maturity = WebUtil.getParameterInt(req, "maturity", null);

        /** 网站地图隐藏入口，并且输入为空，跳转网站地图页面 */
        if (FlyConst.SCENE_GLOBAL_SEARCH.equals(buId)
                && StringUtils.isBlank(title)) {
            return "redirect:/index/webSiteMap";
        }

        /** 构造文章查询参数 */
        FlyContext flyContext = flyContextFacade.getFlyContext(req, resp);
        ArticleQueryParam queryParam = QueryBuilder.newBuilder().flyContext(flyContext).buId(buId)
                .rootPath(rootPath).showMaturity(maturity).searchTitle(title).buildArticleQuery();


        /**导航树*/
        log.info("treeNodes get from File");
        treeFactory.getTreeNodes4Articles(flyContext);

        /**设置用户当前工作空间*/
        flyContext.setCurrentWorkRootPath(rootPath);

        /** 设置回传参数 */
        context.put("buId", buId);
        context.put("title", title);
        context.put("currLocation", "lastEditArticles");
        setMenu(req, context, flyContext);


        return "article/articleList";
    }

    /**
     * 查看最近修改的博客列表
     */
    @GetMapping(value = "catalogTree.do")
    public String catalogTree(HttpServletRequest req, HttpServletResponse resp, ModelMap context) {
        /**获取入参**/
        String buId = req.getParameter("buId");
        String title = req.getParameter("title");
        String rootPath = req.getParameter("rootPath");


        /** 构造文章查询参数 */
        FlyContext flyContext = flyContextFacade.getFlyContext(req, resp);


        /**导航树*/
        List<TreeNode> treeNodes = treeFactory.getTreeNodes4Articles(flyContext);
        context.put("treeScript", treeRenderAdapter.render(treeNodes));

        /**设置用户当前工作空间*/
        flyContext.setCurrentWorkRootPath(rootPath);

        /** 设置回传参数 */
        context.put("buId", buId);
        context.put("title", title);
        context.put("currLocation", "catalogTree");

        return "article/catalogTree";
    }

    @GetMapping(value = "viewArticlePri")
    public String viewArticlePri(HttpServletRequest req, HttpServletResponse resp, ModelMap context) {
        return info(req, resp, context);
    }


    @RequestMapping(value = "info")
    public String info(HttpServletRequest req, HttpServletResponse resp, ModelMap context) {
        var flyContext = flyContextFacade.getFlyContext(req, resp);
        if (null == flyContext.getLoginUser()) {
            return SMVC_REDIRECT_URL + "guest can not viewArticle";
        }

        //异步下载Git
        GitUtil.asynPullAndCommitGit("ArticleController-viewArticle");

        try {
            /** 参数校验 */
            String noteFileStr = req.getParameter("noteFileStr");
            String id = req.getParameter("id");
            if (StringUtils.isBlank(noteFileStr) && StringUtils.isBlank(id)) {
                throw new IllegalArgumentException("article noteFileStr and id is all null");
            }

            /** 文章查询 */
            ArticleView articleView = null;
            if (StringUtils.isNotBlank(noteFileStr)) {
                var filePathDecode = URLDecoder.decode(noteFileStr, StandardCharsets.UTF_8);
                articleView = articleViewQuery.getArticleViewWithFilter(IdPin.of(flyContext.getPin(), filePathDecode), flyContext);
                if (noteFileStr.endsWith("java")) {
                    context.put("viewCode", true);
                }
            } else {
                articleView = articleViewQuery.getArticleViewByIdWithFilter(flyContext, Long.parseLong(id));
            }

            // 构造菜单
            var articleViewMenu = ArticleMenuService.getArticleViewMenu(flyContext, articleView.getCplArticle());

            /** 构造页面展示对象 */
            ArticleInfoVo articleInfoVo = ArticleInfoVo.buildArticleInfoVo(articleView, articleViewMenu, flyContext);
            if (StringUtils.isNotBlank(noteFileStr) && noteFileStr.endsWith("java")) {
                articleInfoVo.setHtml(articleView.getCplArticle().getArticleContentStr());
            }
            context.put("articleInfoVo", articleInfoVo);


            //设置用户当前工作空间
            var articleDirFile = new File(articleView.getCplArticle().getNoteFileStr()).getParentFile();
            flyContext.setCurrentWorkRootPath(articleDirFile.getAbsolutePath());

            //展示同级目录树
            List<TreeNode> treeNodes = treeFactory.getTree4ViewArticle(flyContext, articleView.getCplArticle().getNoteFileStr(), "viewArticle").getTreeNodes();
            context.put("treeScript", treeRenderAdapter.render(treeNodes));

            /** 设置其他页面参数 */
            CplArticle cplArticle = articleView.getCplArticle();
            context.put("cplArticle", cplArticle);
            context.put("noteFileStr", cplArticle.getEncodeNoteFileStr());
            context.put("noteFileStrDecode", cplArticle.getNoteFileStr());
            context.put("canDel", cplArticle.canDel());

            /** 设置首页标志，首页标记控制不展示标题 */
            var reqURI = req.getRequestURI();
            var userHomePage = userService.getUserinfo(flyContext.getPin()).getUserConfig().getHomePage();
            if (StringUtils.isNotBlank(userHomePage) && reqURI.contains(userHomePage)) {
                context.put("homePage", true);
            }

            /** 私有文章接收密钥 */
            if (ArticleAuthEnum.ENCRYPT_PRI.equals(cplArticle.getArticleContent().authEnum())) {
                tokenName = RandomUtil.getRandomString(12);
                context.put("tokenName", tokenName);
            }


            /** 文章分享 */
            var idPin = IdPin.of(flyContext.getPin(), cplArticle.getNoteFileStr());
            context.put("shareBlogIdTtl", authShareService.getShareArticleInfo(idPin));

            //set append
            context.put("append", req.getParameter("append"));

            context.put("menuTopRight", articleInfoVo.getArticleViewMenu());
            context.put("siteDomain", FlyConfig.siteDomain);
            // local mode gate for the "open in local editor" button
            context.put("localMode", FlyConfig.localMode);
            /** 设置其它页面控制 */
            context.put("moreInfo", "");
            context.put("currLocation", "viewArticle");
            context.put("f_option", "view");
            setMenu(req, context, flyContext);
        } catch (Exception e) {
            log.error("viewArticle", e);
            throw e;
        }
        return "article/viewArticle";

    }

    /**
     * Open the article's md file with the OS default editor.
     * Local mode only; the resolved file must stay inside the store root.
     */
    @GetMapping(value = "openLocalEditor")
    public void openLocalEditor(HttpServletRequest req, HttpServletResponse resp) {
        var flyContext = flyContextFacade.getFlyContext(req, resp);
        PrintWriter writer = WebUtil.getPrintWriter(resp);
        if (null == flyContext.getLoginUser()) {
            writer.write("not login");
            return;
        }
        if (!FlyConfig.localMode) {
            writer.write("local mode is off");
            return;
        }
        try {
            String id = WebUtil.getParameterStr(req, "id");
            var articleView = articleViewQuery
                    .getArticleViewByIdWithFilter(flyContext, Long.parseLong(id));
            // same path usage as info(): the server-owned NoteFileStr
            File file = new File(articleView.getCplArticle().getNoteFileStr());
            if (!file.isFile()) {
                writer.write("file missing: " + file);
                return;
            }
            // os default opener: open on macOS, start on Windows
            var cmd = File.separatorChar == '\\'
                    ? new String[]{"cmd", "/c", "start", "", file.getAbsolutePath()}
                    : new String[]{"open", file.getAbsolutePath()};
            new ProcessBuilder(cmd).start();
            writer.write("success");
        } catch (Exception e) {
            log.error("openLocalEditor", e);
            writer.write("open failed: " + e.getMessage());
        }
    }


    @RequestMapping(value = "viewManual")
    public String viewManual(HttpServletRequest req, HttpServletResponse resp, ModelMap context) {
        context.put("manual", manual.getManual());
        return "article/viewManual";
    }

    @RequestMapping(value = "viewDraft")
    public String viewDraft(HttpServletRequest req, HttpServletResponse resp, ModelMap context) {
        FlyContext flyContext = flyContextFacade.getFlyContext(req, resp);
        context.put("text", DraftService.getDraft(flyContext.getPin()));
        return "article/viewTextarea";
    }


}
