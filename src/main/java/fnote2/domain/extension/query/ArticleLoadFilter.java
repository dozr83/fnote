package fnote2.domain.extension.query;

import fnote2.domain.entity.CplArticle;
import fnote2.user.domain.entity.IdPin;

/**
 * @author dozr83
 */
public interface ArticleLoadFilter {
    CplArticle filterCplArticle(CplArticle cplArticle, IdPin idPin, String encryptPwd) ;
}
