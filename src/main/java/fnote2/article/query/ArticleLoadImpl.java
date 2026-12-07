package fnote2.article.query;

import fnote2.domain.infrastructure.ArticleRepository;
import fnote2.common.PathService;
import fnote2.domain.config.FlyContext;

import java.nio.file.Path;

/**
 * query blog by html
 * use cache to perform
 * Created by dozr83 on 2016/3/30.
 */
public class ArticleLoadImpl implements ArticleLoad {
    private ArticleRepository articleRepository;
    //    private List<ArticleLoadFilter> filters;
    private PathService pathService;

    @Override
    public Path getAllArticleDirPaths(FlyContext flyContext) {
        return pathService.getUserDir(flyContext.getPin());
    }


    public void setArticleRepository(ArticleRepository articleRepository) {
        this.articleRepository = articleRepository;
    }

//    public void setFilters(List<ArticleLoadFilter> filters) {
//        this.filters = filters;
//    }

    public ArticleLoadImpl setPathService(PathService pathService) {
        this.pathService = pathService;
        return this;
    }

    @Override
    public ArticleRepository getArticleRepository() {
        return articleRepository;
    }
}
