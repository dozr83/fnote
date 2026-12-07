package fnote2.article.query;

import fnote2.domain.extension.query.ArticleQueryParam;
import fnote2.domain.view.ArticleView4List;
import fnote2.common.util.RepositoryException;

import java.util.List;

/**
 * Created by dozr83 on 2019/6/8.
 */
public interface ArticleQuery {
    List<ArticleView4List> queryShortArticleViews(ArticleQueryParam queryParam) throws RepositoryException;


}
