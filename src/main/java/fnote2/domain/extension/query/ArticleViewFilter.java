
package fnote2.domain.extension.query;

import fnote2.domain.view.ArticleView;
import fnote2.domain.config.FlyContext;

/**
 * Created by dozr83 on 2019/12/1.
 */
public interface ArticleViewFilter {
    public void filter(ArticleView articleView, FlyContext flyContext);
}
