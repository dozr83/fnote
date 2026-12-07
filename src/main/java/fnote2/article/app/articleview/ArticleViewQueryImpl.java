package fnote2.article.app.articleview;

import fnote2.domain.entity.CplArticle;
import fnote2.domain.extension.query.ArticleViewFilter;
import fnote2.domain.view.ArticleView;
import fnote2.domain.view.ArticleViewQuery;
import fnote2.article.query.ArticleLoad;
import fnote2.domain.config.FlyContext;
import fnote2.user.domain.entity.IdPin;

import java.util.List;

/**
 * Created by dozr83 on 2021/10/6
 */
public class ArticleViewQueryImpl implements ArticleViewQuery {
    private ArticleLoad articleLoad;
    private List<ArticleViewFilter> filterList;


    @Override
    public ArticleView getArticleViewByIdWithFilter(FlyContext flyContext, Long id) {
        var cplArticle = getArticleLoad().getCplArticle4ViewById(flyContext, id, flyContext.getEncryptPwd());
        ArticleView articleView = new ArticleView(cplArticle);
        if (null != getFilterList()) {
            for (var filter : getFilterList()) {
                //集合过滤器，为了整体能编排，使用的集合
                if (null != cplArticle) {
                    filter.filter(articleView, flyContext);
                }
            }
        }

        return articleView;
    }

    public ArticleView getArticleViewWithFilter(IdPin idPin, FlyContext flyContext) {
        CplArticle cplArticle = getArticleLoad().getCplArticleDecryptByFilePath(idPin, flyContext.getEncryptPwd());
        if (null == cplArticle) {
            return null;
        }

        ArticleView articleView = new ArticleView(cplArticle);
        if (null != getFilterList()) {
            for (ArticleViewFilter filter : getFilterList()) {
                //集合过滤器，为了整体能编排，使用的集合
                filter.filter(articleView, flyContext);
            }
        }
        return articleView;
    }

    public void setArticleLoad(ArticleLoad articleLoad) {
        this.articleLoad = articleLoad;
    }

    public void setFilterList(List<ArticleViewFilter> filterList) {
        this.filterList = filterList;
    }

    public ArticleLoad getArticleLoad() {
        return articleLoad;
    }

    public List<ArticleViewFilter> getFilterList() {
        return filterList;
    }
}
