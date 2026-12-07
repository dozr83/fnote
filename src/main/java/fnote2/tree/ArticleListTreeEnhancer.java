package fnote2.tree;

import fnote2.tree.entity.Tree;
import fnote2.tree.entity.TreeNode;
import fnote2.article.query.ArticleLoad;
import fnote2.domain.config.FlyContext;
import fnote2.domain.entity.CplArticle;
import org.apache.commons.lang3.tuple.Pair;

import java.io.File;

/**
 * @author dozr83
 */
public class ArticleListTreeEnhancer {

    private ArticleListTreeEnhancer() {}

    public static void enhance(Tree tree, FlyContext flyContext, ArticleLoad articleLoad) {
        if (articleLoad == null) {
            return;
        }

        for (TreeNode treeNode : tree.getTreeNodes()) {
            File file = treeNode.getFile();
            if (file == null || !file.getName().endsWith("flyNote")) {
                continue;
            }

            CplArticle cplArticle = articleLoad.getCplArticle(flyContext, file.getAbsolutePath());
            if (cplArticle == null) {
                continue;
            }

            Pair<String, String> iconPair = TreeIconUtils.getIcon(cplArticle);
            if (iconPair != null) {
                treeNode.setIcon(iconPair.getLeft());
                treeNode.setIconOpen(iconPair.getRight());
            }
        }
    }
}
