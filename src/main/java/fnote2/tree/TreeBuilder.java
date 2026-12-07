package fnote2.tree;

import fnote2.tree.entity.Tree;
import fnote2.tree.entity.TreeNode;
import fnote2.article.query.ArticleLoad;
import fnote2.domain.config.FlyContext;
import org.apache.commons.lang3.tuple.Pair;

import java.io.File;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;

/**
 * @author dozr83
 */
public class TreeBuilder {

    private Tree tree;
    private TreeConfig treeConfig;
    private FileFilter fileFilter;
    private FlyContext flyContext;
    private ArticleLoad articleLoad;
    private FileSystemTreeScanner scanner = new FileSystemTreeScanner();

    public static FileFilter filePredicate4Article = (cfile, ctx) -> {
        if (cfile.isDirectory()) {
            return !Set.of("pic", "picture").contains(cfile.getName());
        }
        String name = cfile.getName();
        return name.endsWith(".md") || name.endsWith("flyNote") || name.endsWith("txt");
    };

    private TreeBuilder() {
        this.tree = new Tree();
    }

    private TreeBuilder(Tree tree) {
        this.tree = tree;
    }

    public static TreeBuilder create() {
        return new TreeBuilder();
    }

    public static TreeBuilder create(Tree tree) {
        return new TreeBuilder(tree);
    }

    public TreeBuilder root(String name, String url) {
        tree.addRoot(name, url);
        return this;
    }

    public TreeBuilder config(TreeConfig treeConfig) {
        this.treeConfig = treeConfig;
        return this;
    }

    public TreeBuilder filter(FileFilter fileFilter) {
        this.fileFilter = fileFilter;
        return this;
    }

    public TreeBuilder context(FlyContext flyContext) {
        this.flyContext = flyContext;
        return this;
    }

    public TreeBuilder articleLoad(ArticleLoad articleLoad) {
        this.articleLoad = articleLoad;
        return this;
    }

    public TreeBuilder scan(File file) {
        return scan(file, tree.getRoot().getId());
    }

    public TreeBuilder scan(File file, int parentNodeId) {
        if (treeConfig.isAddParent()) {
            TreeNode obj = tree.addTreeNode(parentNodeId, file.getName(), TreeUrlUtils.buildFolderUrl(file, treeConfig.getSceneName()));
            parentNodeId = obj.getId();
        }

        BiConsumer<TreeNode, File> folderConsumer = (treeNode, cfile) -> {
            treeNode.setUrl(TreeUrlUtils.buildFolderUrl(cfile, treeConfig.getSceneName()));
        };

        BiConsumer<TreeNode, File> fileConsumer = (treeNode, cfile) -> {
            treeNode.setUrl(TreeUrlUtils.buildFileUrl(cfile, treeConfig.getSceneName()));
            treeNode.setTarget(treeConfig.getTarget());

            Pair<String, String> pair = TreeIconUtils.getIcon(cfile);
            if (pair != null) {
                treeNode.setIcon(pair.getLeft());
                treeNode.setIconOpen(pair.getRight());
            }
        };

        scanner.scanFoldersWithChildren(file, parentNodeId, tree, folderConsumer, fileConsumer, fileFilter, treeConfig.isDelEmpty(), flyContext);
        enhanceNodes();
        return this;
    }

    public TreeBuilder addRootNode(String name, String url) {
        tree.addTreeNodeToRoot(name, url);
        return this;
    }

    private void enhanceNodes() {
        ArticleListTreeEnhancer.enhance(tree, flyContext, articleLoad);
    }

    public Tree buildViewArticle(File file) {
        File album = ViewArticleTreeEnhancer.getAlbum(file);
        if (ViewArticleTreeEnhancer.isAlbum(album)) {
            tree.getRoot().setName(album.getName());
            scan(album, tree.getRoot().getId());
        }

        ViewArticleTreeEnhancer.enhance(tree, file, flyContext, articleLoad);
        return tree;
    }

    public Tree build() {
        return tree;
    }

    public List<TreeNode> buildNodes() {
        return tree.getTreeNodes();
    }
}
