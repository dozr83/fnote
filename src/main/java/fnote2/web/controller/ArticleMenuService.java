package fnote2.web.controller;

import fnote2.domain.entity.CplArticle;
import fnote2.article.web.controller.NoteFileStrUtil;
import fnote2.domain.config.FlyContext;

/**
 * Created by dozr83 on 2021/11/8
 */
public class ArticleMenuService {
    public static String getArticleViewMenu(FlyContext flyContext, CplArticle cplArticle) {
        //全屏或者手机不展示
        if (!flyContext.isLogin() || flyContext.isMobileSite()) {
            return "";
        }
        StringBuilder menuHtml = new StringBuilder();
        String noteFileStrEncode= NoteFileStrUtil.encode(cplArticle.getNoteFileStr());
        if (cplArticle.getArticleOrganize().isHtmlType()) {
            if (cplArticle.getArticleOrganize().getEditMode() == 0) {//普通编辑模式
                menuHtml.append("<a href='/articleMaintain/toEditArticle?edithome=list&noteFileStr=%s'>编辑</a> ".formatted(noteFileStrEncode));
            }
        }
        if (cplArticle.getArticleOrganize().isMdType()) {
            if (cplArticle.getArticleOrganize().getEditMode() == 0) {//普通编辑模式
                menuHtml.append(" <a href='/articleMaintain/toEditArticle?noteFileStr=%s'>简辑</a> ".formatted(noteFileStrEncode));
            }
        }
        menuHtml.append(" <a href='/articleMaintain/toOrganizeBlog?edithome=list&noteFileStr=%s'>组织</a> ".formatted(noteFileStrEncode));
        if (cplArticle.canDel()) {
            menuHtml.append("<a href=\"#\" onclick=\"window.confirm('确定删除?!')?this.href='/articleMaintain/del?noteFileStr=%s':this.href='javascript:void()';\">删除</a> ".formatted(noteFileStrEncode));
        }
        menuHtml.append(" <a href='/article/list?buId=lastEdit'>近期</a> ".formatted(noteFileStrEncode));

        return menuHtml.toString();
    }

}
