package fnote2.article;

import fnote2.domain.entity.CplArticle;
import fnote2.domain.infrastructure.ArticleRepository;
import fnote2.domain.extension.query.ArticleLoadFilter;
import fnote2.user.domain.entity.IdPin;

/**
 * @author dozr83
 */
public class GitArticleLoadFilter implements ArticleLoadFilter {
    private ArticleRepository articleRepository;

    @Override
    public CplArticle filterCplArticle(CplArticle cplArticle, IdPin idPin, String encryptPwd)  {
        //解析,如果是GitHub关联文章，加载关联的内容,补充todo追加
//        if (cplArticle.getArticleContent().title().startsWith("#")) {
//            var cplArticleGit = articleRepository.getCplArticleById4View(idPin, WorkSpaceParam.of(FlyConst.WORKSPACE_GITHUB));
//            cplArticleGit.decryptArticle(encryptPwd);
//            if (null != cplArticleGit) {
//                StringBuilder content = new StringBuilder();
//                content.append(cplArticle.getArticleContent().content()).append(StringConst.N_BR)
//                        .append("<span style='background-color: #D9D9D9 ;padding:5px'>来自Git文件!!!!!!</span>").append(StringConst.N_BR)
//                        .append(cplArticleGit.getArticleContent().title()).append(StringConst.N_BR)
//                        .append(cplArticleGit.getArticleContent().content());
//
//                cplArticle.setArticleContent(cplArticle.getArticleContent().of(content.toString()));
//            }
//        }
        return cplArticle;
    }

    public void setArticleRepository(ArticleRepository articleRepository) {
        this.articleRepository = articleRepository;
    }
}
