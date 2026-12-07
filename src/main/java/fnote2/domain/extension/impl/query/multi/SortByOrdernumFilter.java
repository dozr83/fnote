package fnote2.domain.extension.impl.query.multi;

import fnote2.domain.entity.CplArticle;
import fnote2.domain.extension.query.ArticleQueryParam;
import fnote2.domain.extension.query.CplArticlesFilter;

import java.util.stream.Stream;

/**
 * Created by dozr83 on 2019/12/1.
 */
public class SortByOrdernumFilter implements CplArticlesFilter {

    @Override
    public Stream<CplArticle> filter(Stream<CplArticle> cplArticles, ArticleQueryParam param) {
        return cplArticles.sorted((o1, o2) -> {
            return o2.getArticleOrganize().getOrderNum() - o1.getArticleOrganize().getOrderNum();
        });
    }

}
