package fnote2.domain.extension.modify;

import fnote2.domain.entity.ArticleOrganizeParam;
import fnote2.domain.entity.CplArticle;

/**
 * @author dozr83
 */
public interface ArticleOrganizeFilter {
    CplArticle filterOrganize(ArticleOrganizeParam param, CplArticle cplArticle);
}
