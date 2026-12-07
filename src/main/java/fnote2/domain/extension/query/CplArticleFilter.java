
package fnote2.domain.extension.query;

import fnote2.domain.entity.CplArticle;
import fnote2.common.util.RepositoryException;

/**
 * Created by dozr83 on 2019/12/1.
 */
public interface CplArticleFilter {
    CplArticle filter(CplArticle cplArticle, ArticleQueryParam param) throws RepositoryException;
}
