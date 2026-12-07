package fnote2.article.share;

import fnote2.domain.entity.WorkSpaceParam;
import fnote2.user.domain.entity.IdPin;

/**
 * @author dozr83
 */
public interface AuthShareService {
    void shareArticle(Long id, String pin, String encryptPwd, WorkSpaceParam workSpaceParam) ;

    AuthShareServiceImpl.ShareArticleInfo getShareArticleInfo(IdPin idPin);

    AuthShareServiceImpl.ShareArticleInfo getShareArticleInfo(String shareCode);
}
