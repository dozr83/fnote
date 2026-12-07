
package fnote2.domain.extension.query;

import fnote2.domain.entity.CplArticle;

import java.util.stream.Stream;

/**
 * Created by dozr83 on 2019/12/1.
 */
public interface CplArticlesFilter {
    Stream<CplArticle> filter(Stream<CplArticle> cplArticles, ArticleQueryParam param);
}
