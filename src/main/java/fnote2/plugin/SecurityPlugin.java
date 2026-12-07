package fnote2.plugin;

import fnote2.common.util.RepositoryException;
import fnote2.domain.entity.CplArticle;
import fnote2.domain.extension.query.ArticleQueryParam;
import fnote2.domain.extension.query.CplArticleFilter;

/**
 * 安全插件：保险柜过滤、加密文章解密
 * @author dozr83
 */
public class SecurityPlugin {
    private final PluginContext context;

    public SecurityPlugin(PluginContext context) {
        this.context = context;
    }

    public CplArticleFilter insurance(boolean showInsurance) {
        InsuranceFilter filter = new InsuranceFilter();
        filter.setShowInsurance(showInsurance);
        return filter;
    }

    public CplArticleFilter decrypt() {
        return new DecryptFilter();
    }

    // ==================== 原 InsuranceFilter ====================
    /**
     * 过滤保险柜博客
     */
    public static class InsuranceFilter implements CplArticleFilter {
        //是否展示保险柜内容
        private boolean showInsurance = false;

        @Override
        public CplArticle filter(CplArticle cplArticle, ArticleQueryParam param) throws RepositoryException {
            var clientConfig = param.getFlyContext().getClientConfig();
            //客户短是否查看打开保险柜
            var clientInsurane = clientConfig.isInsurance();
            //如果当前功能允许显示保险柜，并且客户端设置可以查看柜，显示保险内容
            if (showInsurance && clientInsurane) {
                return cplArticle;
            } else {
                //只展示不在保险柜的文章
                if (!cplArticle.getArticleOrganize().isInsurance()) {
                    return cplArticle;
                } else {
                    return null;
                }
            }
        }


        public void setShowInsurance(boolean showInsurance) {
            this.showInsurance = showInsurance;
        }
    }

    // ==================== 原 DecryptFilter ====================
    public static class DecryptFilter implements CplArticleFilter {
        @Override
        public CplArticle filter(CplArticle cplArticle, ArticleQueryParam param) throws RepositoryException {
            if (null == cplArticle) {
                return null;
            }
            return cplArticle.decryptArticle(param.getEncryptPwd());
        }
    }
}
