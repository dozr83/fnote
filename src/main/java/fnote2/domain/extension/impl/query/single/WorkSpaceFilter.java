package fnote2.domain.extension.impl.query.single;

import fnote2.domain.consts.FlyConst;
import fnote2.domain.entity.ArticleOrganize;
import fnote2.domain.entity.CplArticle;
import fnote2.domain.extension.query.ArticleQueryParam;
import fnote2.domain.extension.query.CplArticleFilter;
import fnote2.common.util.RepositoryException;
import org.apache.commons.lang3.StringUtils;

/**
 * 工作空间文章过滤
 * @author dozr83
 */
public class WorkSpaceFilter implements CplArticleFilter {
    @Override
    public CplArticle filter(CplArticle cplArticle, ArticleQueryParam param) throws RepositoryException {
        var clientConfig = param.getFlyContext().getClientConfig();
        String workspace = clientConfig.getWorkspace();
        return filter(cplArticle, workspace);
    }


    public static CplArticle filter(CplArticle cplArticle, String workspace) {
        if ("md".equals(cplArticle.getType())) {
            return cplArticle;
        }
        //没有设置默认按照严格的公司空间，工作空间过滤
        if (StringUtils.isBlank(workspace)) {
            workspace = ArticleOrganize.WORKSPACE_COMPANY;
        }

        if (ArticleOrganize.WORKSPACE_COMPANY.equals(workspace)) {
            for (String notName : FlyConst.workNotDisplayFileNames) {
                if (cplArticle.getNoteFileStr().contains(notName)) {
                    return null;
                }
            }

            //公司不展示个人
            if (ArticleOrganize.WORKSPACE_PERSON.equals(cplArticle.getArticleOrganize().getWorkspace())) {
                return null;
            } else {
                return cplArticle;
            }
        } else {
            //展示全部
            return cplArticle;
        }
    }

}