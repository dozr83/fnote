package fnote2.domain.infrastructure;

import fnote2.domain.entity.CplArticle;
import fnote2.user.domain.entity.IdPin;

import java.nio.file.Path;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * @author dozr83
 */
public interface ArticleRepository {
    //快速，可以接受一点延迟
    CplArticle getCplArticleById4View(IdPin idPin);

    CplArticle getCplArticleById4ViewById(String pin, Path rootPath, long id);

    void deleteCplArticleById(IdPin idPin);


    /** 产生方持有并关闭 Files.walk 的资源，调用方在 action 里消费流（可 limit 短路） */
    <R> R streamCplArticles(String pin, Path rootPath, Function<Stream<CplArticle>, R> action);

    String insertCplArticle(CplArticle cplArticle);

    void updateCplArticle(CplArticle cplArticle);

    //准确
    CplArticle getCplArticleById4Edit(IdPin idPin);


}
