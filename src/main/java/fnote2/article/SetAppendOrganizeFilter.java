package fnote2.article;

import fnote2.domain.entity.ArticleOrganizeParam;
import fnote2.domain.entity.CplArticle;
import fnote2.domain.extension.modify.ArticleOrganizeFilter;

/**
 * @author dozr83
 */
public class SetAppendOrganizeFilter implements ArticleOrganizeFilter {
    public CplArticle filterOrganize(ArticleOrganizeParam param, CplArticle cplArticle)  {
//        //判断是否设置了只读
//        if (cplArticle.getArticleOrganize().getEditMode() == ArticleOrganize.EDITMODE_EDIT && param.getEditMode() == ArticleOrganize.EDITMODE_APPEND) {
//            cplArticle.decryptArticle(param.getEncryptPwd());
//            cplArticle.appendFrontOfContent(cplArticle.getIdPin(), "<span style='background-color: #D9D9D9 ;padding:5px'>文章锁定于%s，只可追加-文章锁定于%s，只可追加-文章锁定于%s，只可追加!!!!!!</span>".formatted(DateUtil.getCurrDateStr(), DateUtil.getCurrDateStr(), DateUtil.getCurrDateStr()));
//            cplArticle.encryptArticle(param.getEncryptPwd());
//        }
        return cplArticle;
    }
}
