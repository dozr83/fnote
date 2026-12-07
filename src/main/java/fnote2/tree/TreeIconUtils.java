package fnote2.tree;

import fnote2.domain.entity.ArticleOrganize;
import fnote2.domain.entity.CplArticle;
import org.apache.commons.lang3.tuple.Pair;

import java.io.File;

/**
 * @author dozr83
 */
public class TreeIconUtils {

    private static final String BASE_PATH = "/js/dtree/img/";

    private TreeIconUtils() {}

    public static Pair<String, String> getIcon(File file) {
        String name = file.getName();
        if (name.endsWith("flyNote")) {
            return Pair.of(BASE_PATH + "article.svg", BASE_PATH + "article.svg");
        } else if (name.endsWith(".md")) {
            return Pair.of(BASE_PATH + "markdown.svg", BASE_PATH + "markdown.svg");
        } else if (name.endsWith(".doc") || name.endsWith(".docx")) {
            return Pair.of(BASE_PATH + "word.svg", BASE_PATH + "word.svg");
        } else if (name.endsWith(".ppt") || name.endsWith(".pptx")) {
            return Pair.of(BASE_PATH + "ppt.svg", BASE_PATH + "ppt.svg");
        }
        return null;
    }

    public static Pair<String, String> getIcon(CplArticle article) {
        int textType = article.getArticleOrganize().getTextType();
        String mdEditor = article.getArticleOrganize().getMdEditor();

        if (ArticleOrganize.TYPE_HTML == textType) {
            return Pair.of(BASE_PATH + "richtext.svg", BASE_PATH + "richtext.svg");
        } else if ("2".equals(mdEditor) || "ckEditor".equals(mdEditor)) {
            // 历史 CK/可视编辑器文章使用富文本图标
            return Pair.of(BASE_PATH + "richtext.svg", BASE_PATH + "richtext.svg");
        } else {
            return Pair.of(BASE_PATH + "markdown.svg", BASE_PATH + "markdown.svg");
        }
    }
}
