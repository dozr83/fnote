package fnote2.domain.view;

import fnote2.domain.config.FlyContext;
import fnote2.user.domain.entity.IdPin;

/**
 * @author dozr83
 */
public interface ArticleViewQuery {


    ArticleView getArticleViewByIdWithFilter(FlyContext flyContext, Long id);

    ArticleView getArticleViewWithFilter(IdPin idPin, FlyContext flyContext) ;

}
