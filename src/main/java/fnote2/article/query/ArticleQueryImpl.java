package fnote2.article.query;

import fnote2.domain.entity.CplArticle;
import fnote2.domain.extension.query.ArticleQueryParam;
import fnote2.domain.extension.query.CplArticleFilter;
import fnote2.domain.extension.query.CplArticlesFilter;
import fnote2.domain.infrastructure.ArticleRepository;
import fnote2.domain.view.ArticleView4List;
import fnote2.common.util.FlyPreconditions;
import fnote2.common.PathService;
import fnote2.common.util.RepositoryException;
import org.apache.commons.lang3.StringUtils;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * query blog by html
 * use cache to perform
 * Created by dozr83 on 2016/3/30.
 */
public class ArticleQueryImpl implements ArticleQuery {

    private ArticleRepository articleRepository;
    //列表过滤
    private Map<String, List<CplArticlesFilter>> articleListFilterMap;
    //单个过滤
    private Map<String, List<CplArticleFilter>> singleArticleFilterMap;
    private static final int MAX_ARTICLES = 10000;

    private PathService pathService;

    @Override
    public List<ArticleView4List> queryShortArticleViews(ArticleQueryParam queryParam) throws RepositoryException {
        FlyPreconditions.requireNotEmpty(queryParam, "QueryParam must not be null or empty");

        //定义查询结果
        final List<CplArticle> filteredArticles = new ArrayList<>();


        //遍历路径，执行查询,使用回调函数,在回调函数中执行扩展点，目的是一次遍历直接出结果
        Path path = getQueryArticlePaths(queryParam);
        articleRepository.streamCplArticles(queryParam.getPin(), path)
                .limit(MAX_ARTICLES)
                .map(a -> exeFilter4Article(a, queryParam))
                .filter(Objects::nonNull)
                .forEach(filteredArticles::add);

        //转换为展示对象
        return exeFilter4ArticleList(filteredArticles.stream(), queryParam)
                .map(article -> new ArticleView4List(article, queryParam.getFlyContext()))
                .toList();

    }


    private CplArticle exeFilter4Article(CplArticle article, ArticleQueryParam queryParam) {
        if (null == article) {
            return null;
        }
        //执行单个文章扩展点
        List<CplArticleFilter> filterList = singleArticleFilterMap.get(queryParam.getBuId());
        if (filterList != null) {
            for (CplArticleFilter filter : filterList) {
                //集合过滤器，为了整体能编排，使用的集合
                if (null != article)
                    article = filter.filter(article, queryParam);
            }
        }
        return article;
    }

    private Stream<CplArticle> exeFilter4ArticleList(Stream<CplArticle> articles, ArticleQueryParam queryParam) {
        //执行文章列表扩展点

        List<CplArticlesFilter> filterList = articleListFilterMap.get(queryParam.getBuId());
        if (filterList != null) {
            for (CplArticlesFilter filter : filterList) {
                //集合过滤器，为了整体能编排，使用的集合
                articles = filter.filter(articles, queryParam);
            }
        }
        return articles;
    }

    private Path getQueryArticlePaths(ArticleQueryParam queryParam) {
        if (StringUtils.isNotBlank(queryParam.getRootPath())) {
            //指定目录文章
            return Path.of(queryParam.getRootPath());
        }
        //查询用户默认目录文章
        return pathService.getUserDir(queryParam.getFlyContext().getPin());
    }

    public void setPathService(PathService pathService) {
        this.pathService = pathService;
    }

    public void setArticleRepository(ArticleRepository articleRepository) {
        this.articleRepository = articleRepository;
    }

    public void setCplArticlesFilterMap(Map<String, List<CplArticlesFilter>> cplArticlesFilterMap) {
        this.articleListFilterMap = cplArticlesFilterMap;
    }

    public void setCplArticleFilterMap(Map<String, List<CplArticleFilter>> cplArticleFilterMap) {
        this.singleArticleFilterMap = cplArticleFilterMap;
    }
}
