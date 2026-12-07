package fnote2.tree;

import fnote2.tree.entity.Tree;
import fnote2.tree.entity.TreeNode;
import fnote2.article.query.ArticleLoad;
import fnote2.domain.config.FlyContext;
import fnote2.domain.entity.CplArticle;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;

import java.io.File;

/**
 * @author dozr83
 */
public class ViewArticleTreeEnhancer {

    private ViewArticleTreeEnhancer() {}

    public static void enhance(Tree tree, File file, FlyContext flyContext, ArticleLoad articleLoad) {
        File album = getAlbum(file);
        if (isAlbum(album)) {
            tree.getRoot().setName(album.getName());
            return;
        }

        if (articleLoad == null) {
            return;
        }

        CplArticle cplArticle = articleLoad.getCplArticle(flyContext, file.getAbsolutePath());
        if (cplArticle == null) {
            return;
        }

        Pair<String, String> iconPair = TreeIconUtils.getIcon(cplArticle);
        if (iconPair != null) {
            tree.getRoot().setIcon(iconPair.getLeft());
            tree.getRoot().setIconOpen(iconPair.getRight());
        }

        parseMdStr2OutLine(tree, cplArticle.getArticleContent().content(), tree.getRoot());
    }

    public static boolean isAlbum(File file) {
        if (null == file) {
            return false;
        }
        if (!file.isDirectory()) {
            return false;
        }
        return file.getName().startsWith("-") || file.getName().endsWith("-");
    }

    public static File getAlbum(File file) {
        File fileP = file.getParentFile();
        for (int i = 0; i <= 3; i++) {
            if (fileP == null) {
                return null;
            }
            if (isAlbum(fileP)) {
                return fileP;
            }
            fileP = fileP.getParentFile();
        }
        return null;
    }

    private static void parseMdStr2OutLine(Tree tree, String content, TreeNode treeNodeParent) {
        var mdStr = content;
        var id = 0;
        for (var lineStr : mdStr.split(StringUtils.LF)) {
            boolean add = false;
            if (lineStr.startsWith("######")) {
            } else if (lineStr.startsWith("#####")) {
            } else if (lineStr.startsWith("####")) {
            } else if (lineStr.startsWith("###")) {
                add = true;
                id++;
            } else if (lineStr.startsWith("##")) {
                add = true;
                id++;
            } else if (lineStr.startsWith("#")) {
                add = true;
                id++;
            }
            if (add) {
                String name = lineStr.replaceAll("#", "").trim();
                TreeNode treeNode = tree.addTreeNodeNotTrim(treeNodeParent.getId(), name, "");
                treeNode.setIcon("/js/dtree/img/empty.gif");
                treeNode.setIconOpen("/js/dtree/img/empty.gif");
                treeNode.setUrl("#section-" + (id));
            }
        }
    }
}
