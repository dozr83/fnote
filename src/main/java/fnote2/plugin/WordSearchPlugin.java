package fnote2.plugin;

import fnote2.common.util.RepositoryException;
import fnote2.domain.entity.ArticleAuthEnum;
import fnote2.domain.entity.CplArticle;
import fnote2.domain.extension.query.ArticleQueryParam;
import fnote2.domain.extension.query.CplArticleFilter;

/**
 * 全文搜索插件：按标题/内容命中
 * @author dozr83
 */
public class WordSearchPlugin {
    private final PluginContext context;

    public WordSearchPlugin(PluginContext context) {
        this.context = context;
    }

    public CplArticleFilter wordSearchFilter() {
        return new WordSearchFilter();
    }

    // ==================== 原 WordSearchFilter ====================
    public static class WordSearchFilter implements CplArticleFilter {
        @Override
        public CplArticle filter(CplArticle cplArticle, ArticleQueryParam param) throws RepositoryException {
            if (cplArticle.getArticleContent().title().toLowerCase().contains(param.getSearchTitle().toLowerCase())) {
                cplArticle.getArticleOrganize().setOrderNum(Integer.MAX_VALUE);
                return cplArticle;
            }
            if (!ArticleAuthEnum.ENCRYPT_PRI.equals(cplArticle.getArticleContent().authEnum())
                    && cplArticle.getArticleContent().content().toLowerCase().contains(param.getSearchTitle().replaceAll("@", "").toLowerCase())) {
                return cplArticle;
            }
            return null;
        }


    }
}
