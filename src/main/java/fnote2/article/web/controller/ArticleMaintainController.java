package fnote2.article.web.controller;

import fnote2.domain.entity.*;
import fnote2.tree.TreeFactory;
import fnote2.tree.TreeUrlUtils;
import fnote2.tree.TreeRenderAdapter;
import fnote2.tree.entity.TreeNode;
import java.util.List;
import fnote2.common.http.CookiesUtil;
import fnote2.common.http.WebUtil;
import fnote2.common.util.DateUtil;
import fnote2.common.util.FlyPreconditions;
import fnote2.application.manual.ManualService;
import fnote2.article.maintain.ArticleMaintain;
import fnote2.article.maintain.DraftService;
import fnote2.article.share.AuthShareService;
import fnote2.domain.config.FlyConfig;
import fnote2.domain.config.FlyContext;
import fnote2.domain.config.FlyContextFacade;
import fnote2.user.domain.entity.IdPin;
import fnote2.web.controller.MenuController;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.PrintWriter;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 博客管理，会改变数据
 * 读写分离
 *
 * @author dozr83
 */
@Controller
@RequestMapping("/articleMaintain")
public class ArticleMaintainController extends MenuController {
    @Resource
    private ArticleMaintain articleMaintain;
    @Resource
    private ManualService manual;
    @Resource
    private AuthShareService authShareService;
    @Resource
    private FlyContextFacade flyContextFacade;
    @Resource
    private TreeFactory treeFactory;
    
    @Resource
    private TreeRenderAdapter treeRenderAdapter;

    @Value("${tinyMceApiKey:no-api-key}")
    private String tinyMceApiKey;

    @RequestMapping(value = "addBlog4Md")
    public String addOrEditMdArticle(HttpServletRequest req,
                                     HttpServletResponse resp, ModelMap context)  {
        var loginUser = flyContextFacade.getLoginUser(req);
        Objects.requireNonNull(loginUser, "guest can't addOrEditMdArticle");
        MdArticleParam mdArticleParam = new MdArticleParam()
                .setNoteFileStr(getNoteFileStrFromReq(req))
                .setMdContent(req.getParameter("mdContent"))
                .setPin(loginUser.pin());


        if (WorkSpaceParam.WORKSPACE_PERSON.equals(flyContextFacade.getClientConfig(req, resp).getWorkspace())) {
            mdArticleParam.setWorkspace(WorkSpaceParam.WORKSPACE_PERSON);
        } else {
            mdArticleParam.setWorkspace(WorkSpaceParam.WORKSPACE_COMPANY);
        }
        CplArticle cplArticle = articleMaintain.addOrEditMdArticle(mdArticleParam);

        //保险柜直接调整浏览页面
        if (cplArticle.getArticleContent().isInsurance()) {
            return "redirect:/article/info?noteFileStr=%s".formatted(NoteFileStrUtil.encode(cplArticle.getNoteFileStr()));
        } else {
//            return "redirect:/article/list?buId=lastEdit";
            return "redirect:" + TreeUrlUtils.buildFileUrl(new File(cplArticle.getNoteFileStr()), "editArticle");
        }
    }

    public String getNoteFileStrFromReq(HttpServletRequest req) {
        return URLDecoder.decode(WebUtil.getParameterStr(req, "noteFileStr"), StandardCharsets.UTF_8);
    }

    private WorkSpaceParam getWorkSpace(HttpServletRequest req, HttpServletResponse resp) {
        return WorkSpaceParam.of(flyContextFacade.getClientConfig(req, resp).getWorkspace());
    }

    @RequestMapping(value = "organizeArticle")
    public String organizeArticle(ArticleOrganizeParam organizeParam, HttpServletRequest req,
                                  HttpServletResponse resp, ModelMap context)  {
        var flyContext = flyContextFacade.getFlyContext(req, resp);
        Objects.requireNonNull(flyContext.getLoginUser(), "guest can't organizeArticle");
        var noteFileStr = getNoteFileStrFromReq(req);
        CplArticle cplArticle = articleMaintain.updateArticleOrganize(IdPin.of(flyContext.getPin(), noteFileStr), organizeParam);
        return "redirect:/articleMaintain/toOrganizeBlog?noteFileStr=" + URLEncoder.encode(cplArticle.getNoteFileStr(), StandardCharsets.UTF_8);
    }

    @RequestMapping(value = "append")
    public String append(String appendPre, HttpServletRequest req,
                         HttpServletResponse resp, ModelMap context)  {
        var flyContext = flyContextFacade.getFlyContext(req, resp);
        Objects.requireNonNull(flyContext.getLoginUser(), "guest can't append");
        var idPin = IdPin.of(flyContext.getPin(), getNoteFileStrFromReq(req));
        articleMaintain.appendFrontOfContent(idPin, appendPre, flyContext.getUserConfig().getMima());
        // sleep for unsync
        try {
            TimeUnit.SECONDS.sleep(1);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return "redirect:/article/info?noteFileStr=%s&append=true".formatted(NoteFileStrUtil.encode(getNoteFileStrFromReq(req)));
    }


    /**
     * 分享博客
     */
    @RequestMapping(value = "shareBlog")
    public String shareArticle(Long id, HttpServletRequest req,
                               HttpServletResponse resp, ModelMap context)  {
        FlyPreconditions.requireNotEmpty(id, "shared fail! id is null");
        var flyContext = flyContextFacade.getFlyContext(req, resp);
        Objects.requireNonNull(flyContext.getLoginUser(), "guest can't shared");
        //生成共享码
        WorkSpaceParam workSpaceParam = getWorkSpace(req, resp);
        authShareService.shareArticle(id, flyContext.getPin(), flyContext.getEncryptPwd(), workSpaceParam);
        return "redirect:/article/info?noteFileStr=" + id;

    }


    @RequestMapping(value = "editRichText")
    public String editRichText(RichArticleParam richArticleParam, HttpServletRequest req,
                               HttpServletResponse resp, ModelMap context)  {
        CplArticle cplArticle = doEditRichText(richArticleParam, req, resp);
        // sleep for unsync
        try {
            TimeUnit.SECONDS.sleep(1);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return "redirect:" + TreeUrlUtils.buildFileUrl(new File(cplArticle.getNoteFileStr()), "editArticle");
//        return "redirect:/article/list?buId=lastEdit";

    }

    private CplArticle doEditRichText(RichArticleParam richArticleParam, HttpServletRequest req, HttpServletResponse resp)  {
        var flyContext = flyContextFacade.getFlyContext(req, resp);
        Objects.requireNonNull(flyContext.getLoginUser(), "guest can't editorBlog");
        FlyPreconditions.requireNotEmpty(richArticleParam.getNoteFileStr(), "id can't be null");
        richArticleParam.setNoteFileStr(URLDecoder.decode(richArticleParam.getNoteFileStr(), StandardCharsets.UTF_8));
        richArticleParam.setPin(flyContext.getPin());
        WorkSpaceParam workSpaceParam = getWorkSpace(req, resp);
        return articleMaintain.updateRichArticle(richArticleParam, workSpaceParam);
    }

    @RequestMapping(value = "ajaxSaveRichText")
    public void ajaxSaveRichText(RichArticleParam richArticleParam, HttpServletRequest req,
                                 HttpServletResponse resp, ModelMap context)  {
        var flyContext = flyContextFacade.getFlyContext(req, resp);
        Objects.requireNonNull(flyContext.getLoginUser(), "guest can't append");
        PrintWriter writer = null;
        resp.setCharacterEncoding("utf-8");
        resp.setContentType("text/html; charset=utf-8");
        boolean ajax = "XMLHttpRequest".equals(req.getHeader("X-Requested-With"));

        FlyPreconditions.checkStateTrue(!ajax, "not Ajax request");
        richArticleParam.setNoteFileStr(URLDecoder.decode(richArticleParam.getNoteFileStr(), StandardCharsets.UTF_8));
        //	System.out.println("ajax"+ajax+req.getHeader("X-Requested-With"));
        try {
            writer = resp.getWriter();

            doEditRichText(richArticleParam, req, resp);
            writer.write("保存成功！");
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }


    }

    /**
     * 异步添加博客
     */
    @RequestMapping(value = "ajaxSave")
    public void ajaxSave(MdArticleParam mdArticleParam, HttpServletRequest req,
                         HttpServletResponse resp, ModelMap context)  {
        var flyContext = flyContextFacade.getFlyContext(req, resp);
        Objects.requireNonNull(flyContext.getLoginUser(), "guest can't append");
        PrintWriter writer = null;
        resp.setCharacterEncoding("utf-8");
        resp.setContentType("text/html; charset=utf-8");
        boolean ajax = "XMLHttpRequest".equals(req.getHeader("X-Requested-With"));
        mdArticleParam.setNoteFileStr(URLDecoder.decode(mdArticleParam.getNoteFileStr(), StandardCharsets.UTF_8));
        FlyPreconditions.checkStateTrue(!ajax, "not Ajax request");
        //	System.out.println("ajax"+ajax+req.getHeader("X-Requested-With"));
        try {
            writer = resp.getWriter();
            var msg = new StringBuilder();
            msg.append(DateUtil.getDateStr(new Date()));

            if (StringUtils.isNotBlank(mdArticleParam.getMdContent())) {
                try {
                    DraftService.setDraft(flyContext.getPin(), mdArticleParam.getMdContent());
                    msg.append("保存成功！");
                } catch (Exception e) {
                    msg.append(e.getMessage()).append(" ");
                }
            }
            writer.write(msg.toString());
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }


    }


    /**
     * 到添加博客
     */
    @RequestMapping(value = "toAddBlog")
    public String toAddMdArticle(HttpServletRequest req,
                                 HttpServletResponse resp, ModelMap modelMap)  {
        var flyContext = flyContextFacade.getFlyContext(req, resp);
        //权限判定
        Objects.requireNonNull(flyContext.getLoginUser(), "guest can't append");

        modelMap.put("editor", 1);//默认使用markdown
        modelMap.put("addArticleManual", manual.getAddArticleManual());
        modelMap.put("currLocation", "toAddMdArticle");
        modelMap.put("rootPath", FlyContext.getCurrentWorkRootPath(flyContext.getPin()));
        modelMap.put("add", true);

        //设置返回页
        CookiesUtil.addHttpOnlyCookieEncode(req, resp, "edithome",
                req.getHeader("Referer"), 10000000);
        return "article/editMdArticle";

    }

    /**
     * 到添加和修改博客
     */
    @RequestMapping(value = "toEditArticle")
    public String toEditArticle(String noteFileStr, HttpServletRequest req,
                                HttpServletResponse resp, ModelMap modelMap)  {
        var flyContext = flyContextFacade.getFlyContext(req, resp);
        //权限判定
        FlyPreconditions.requireNotEmpty(flyContext.getLoginUser(), "guest can't append");
        WorkSpaceParam workSpaceParam = getWorkSpace(req, resp);

        // 如果是修改，加载修改内容
        noteFileStr = URLDecoder.decode(noteFileStr, StandardCharsets.UTF_8);
        CplArticle cplArticle = articleMaintain.getCplArticleDecrypt(IdPin.of(flyContext.getPin(), noteFileStr), flyContext.getUserConfig().getMima());

        //设置用户当前工作空间
        File file = new File(noteFileStr);
        File parentFile = file.getParentFile();
        flyContext.setCurrentWorkRootPath(parentFile.getAbsolutePath());
        List<TreeNode> treeNodes = treeFactory.getTree4ViewArticle(flyContext, noteFileStr, "editArticle").getTreeNodes();
        modelMap.put("treeScript", treeRenderAdapter.render(treeNodes));
        PicCache.cachePic(parentFile);

        //路由兼容富文本编辑器
        if (cplArticle.getArticleOrganize().isTextType(ArticleOrganize.TYPE_HTML)) {
            modelMap.put("tinyMceApiKey", tinyMceApiKey);

            // 设置手机
            var mobileSite = WebUtil.isFromPhone(req);
            // 如果是修改，加载修改内容
            //转义为了防止影响mce的展示,删除测试影响
            //  cplArticle.encodeHtml();
            // 下载时直接使用
            modelMap.put("cplArticle", cplArticle);
//            cplArticle.getArticleContent().replaceContentGtLt();
            System.out.println(cplArticle.getArticleContent().content());

            if (!mobileSite) {
                modelMap.put("ajaxSave", flyContext.getUserConfig().autoSave);
            } else {
                modelMap.put("ajaxSave", false);
            }
            modelMap.put("ajaxSave", false);
            //展示图片
//        Collection<File> files = FileUtil.listDirFiles(NetDiskConfig.getPicDir(flyContext.getPin()) + "/" + article.getId());
//        modelMap.put("fileInfos", FileInfoUtil.getFileInfos(files));

            modelMap.put("currLocation", "修改博客");

            modelMap.put("blogAuthEnums", ArticleAuthEnum.values());
            //设置返回页
            CookiesUtil.addHttpOnlyCookieEncode(req, resp, "edithome",
                    req.getHeader("Referer"), 10000000);
            return "article/editRichText";
        } else {
            var alterBlogParam = MdArticleParam.convert2MdParam(cplArticle);
            modelMap.put("alterBlogParam", alterBlogParam);


            //设定自动保存
            if (WebUtil.isFromPc(req)) {
                modelMap.put("ajaxSave", flyContext.getUserConfig().autoSave);
            } else {
                modelMap.put("ajaxSave", false);
            }

            //展示图片
//        Collection<File> files = FileUtil.listDirFiles(NetDiskConfig.getPicDir(flyContext.getPin()) + "/" + article.getId());
//        modelMap.put("fileInfos", FileInfoUtil.getFileInfos(files));

            modelMap.put("currLocation", "toEditArticle");
            //设置返回页
            CookiesUtil.addHttpOnlyCookieEncode(req, resp, "edithome",
                    req.getHeader("Referer"), 10000000);

            // sleep for unsync
            try {
                TimeUnit.SECONDS.sleep(1);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            modelMap.put("menu", getMenu(req, flyContext));
            // CKEditor 已移除，历史 mdEditor=2/ckEditor 统一回退到 Markdown 编辑器
            return "article/editMdArticle";
        }


    }

    @RequestMapping(value = "toViewSourceCode")
    public String toViewSourceCode(String noteFileStr, HttpServletRequest req,
                                   HttpServletResponse resp, ModelMap modelMap)  {
        var flyContext = flyContextFacade.getFlyContext(req, resp);
        //权限判定
        FlyPreconditions.requireNotEmpty(flyContext.getLoginUser(), "guest can't append");
        WorkSpaceParam workSpaceParam = getWorkSpace(req, resp);

        // 如果是修改，加载修改内容
        noteFileStr = URLDecoder.decode(noteFileStr, StandardCharsets.UTF_8);
        var cplArticle = articleMaintain.getCplArticleDecrypt(IdPin.of(flyContext.getPin(), noteFileStr), flyContext.getUserConfig().getMima());
        var alterBlogParam = MdArticleParam.convert2MdParam(cplArticle);
        //替换图床
        alterBlogParam.setMdContent(alterBlogParam.getMdContent().replaceAll("https://raw.githubusercontent.com/testuser/pic/master/", FlyConfig.picBedUrl));
        modelMap.put("alterBlogParam", alterBlogParam);

        return "article/viewSourceCode";


    }

    /**
     * 到添加和修改博客
     */
    @RequestMapping(value = "del")
    public String del(String noteFileStr, HttpServletRequest req,
                      HttpServletResponse resp, ModelMap modelMap)  {
        var flyContext = flyContextFacade.getFlyContext(req, resp);
        noteFileStr = URLDecoder.decode(noteFileStr, StandardCharsets.UTF_8);
        //权限判定
        Objects.requireNonNull(flyContext.getLoginUser(), "guest can't append");
        WorkSpaceParam workSpaceParam = getWorkSpace(req, resp);
        articleMaintain.deleteArticleById(IdPin.of(flyContext.getPin(), noteFileStr), workSpaceParam);

        return "redirect:/article/list?buId=lastEdit";
    }


    /**
     * 到添加和修改博客
     */
    @RequestMapping(value = "toOrganizeBlog")
    public String toOrganizeArticle(String noteFileStr, HttpServletRequest req,
                                    HttpServletResponse resp, ModelMap modelMap)  {
        var flyContext = flyContextFacade.getFlyContext(req, resp);
        Objects.requireNonNull(flyContext.getLoginUser(), "guest can't append");
        noteFileStr = URLDecoder.decode(noteFileStr, StandardCharsets.UTF_8);
        // 设置手机
        var mobileSite = WebUtil.isFromPhone(req);
        // 如果是修改，加载修改内容
        FlyPreconditions.requireNotEmpty(noteFileStr, "id can't be null");
        var cplArticle = articleMaintain.getCplArticleDecrypt(IdPin.of(flyContext.getPin(), noteFileStr), flyContext.getEncryptPwd());
        modelMap.put("cplArticle", cplArticle);
        ArticleOrganizeParam organizeParam = BeanConvert.organize2Param(cplArticle);
        modelMap.put("organize", organizeParam);

        if (!mobileSite) {
            modelMap.put("ajaxSave", flyContext.getUserConfig().autoSave);
        } else {
            modelMap.put("ajaxSave", false);
        }
        modelMap.put("editor", cplArticle.getArticleOrganize().getTextType());
        //展示图片
//        Collection<File> files = FileUtil.listDirFiles(NetDiskConfig.getPicDir(flyContext.getPin()) + "/" + cplArticle.getArticle().getId());
//        modelMap.put("fileInfos", FileInfoUtil.getFileInfos(files));

        modelMap.put("currLocation", "修改博客");

        modelMap.put("blogAuthEnums", ArticleAuthEnum.values());
        //设置返回页
        CookiesUtil.addHttpOnlyCookieEncode(req, resp, "edithome",
                req.getHeader("Referer"), 10000000);
        return "article/organizeArticle";
    }


}
