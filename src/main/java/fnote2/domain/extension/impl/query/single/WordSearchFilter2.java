package fnote2.domain.extension.impl.query.single;

import fnote2.domain.entity.ArticleAuthEnum;
import fnote2.domain.entity.CplArticle;
import fnote2.domain.extension.query.ArticleQueryParam;

import java.util.function.BiFunction;

/**
 * @author dozr83
 */
public class WordSearchFilter2 implements BiFunction<CplArticle, ArticleQueryParam, CplArticle> {

    @Override
    public CplArticle apply(CplArticle cplArticle, ArticleQueryParam param) {
        if (cplArticle.getArticleContent().title().toLowerCase().contains(param.getSearchTitle().toLowerCase())) {
            return cplArticle;
        }
        if (!ArticleAuthEnum.ENCRYPT_PRI.equals(cplArticle.getArticleContent().authEnum()) &&
                cplArticle.getArticleContent().content().toLowerCase().contains(param.getSearchTitle().replaceAll("@", "").toLowerCase())) {
            return cplArticle;
        }
        return null;
    }
}
