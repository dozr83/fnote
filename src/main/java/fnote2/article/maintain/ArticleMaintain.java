package fnote2.article.maintain;

import fnote2.domain.entity.*;
import fnote2.user.domain.entity.IdPin;

/**
 * 此处的标准：不可分割的领域操作认为是领域服务，在此基础上添加的权限认证等认为是应用服务，如果应用服务过于简单，会直接写到Conrler
 * Created by dozr83 on 2019/3/2.
 */
public interface ArticleMaintain {
    CplArticle addOrEditMdArticle(MdArticleParam mdArticleParam) ;

    CplArticle insertRichArticle(RichArticleParam richArticleParam) ;

    void appendFrontOfContent(IdPin idPin, String appendStr, String encryptPwd) ;

    CplArticle insertMdArticle(MdArticleParam mdArticleParam) ;

    CplArticle updateMdArticle(MdArticleParam mdArticleParam) ;

    CplArticle updateArticleOrganize(IdPin idPin, ArticleOrganizeParam organize) ;

    CplArticle updateRichArticle(RichArticleParam richArticleParam, WorkSpaceParam workSpaceParam) ;

    void deleteArticleById(IdPin idPin, WorkSpaceParam workSpaceParam) ;

    //业务层知道是否加密，持久化层不知道
    CplArticle getCplArticleDecrypt(IdPin idPin, String encryptPwd) ;


}
