package fnote2.tree;

import fnote2.tree.entity.Tree;
import fnote2.tree.entity.TreeNode;
import fnote2.article.query.ArticleLoad;
import fnote2.common.PathService;
import fnote2.domain.consts.FlyConst;
import fnote2.domain.entity.ArticleOrganize;
import fnote2.domain.config.FlyContext;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author dozr83
 */
public class TreeFactory {

    private ArticleLoad articleLoad;
    private PathService pathService;
    protected Map<String, TreeConfig> treeConfigMap;

    private FileFilter filePredicate4Browser = (cfile, flyContext) -> {
        if (cfile.isDirectory()) {
            return !cfile.getName().equals("pic") && !cfile.getName().equals("picture");
        } else {
            String name = cfile.getName();
            return name.endsWith(".md") || name.endsWith("flyNote") || name.endsWith(".txt");
        }
    };

    private FileFilter treeFilePredicate = (cfile, flyContext) -> {
        if (cfile.isDirectory()) {
            if (ArticleOrganize.WORKSPACE_COMPANY.equals(flyContext.getClientConfig().getWorkspace())) {
                if (FlyConst.workNotDisplayFileNames.contains(cfile.getName())) {
                    return false;
                }
                if (cfile.getName().contains("9999")) {
                    return false;
                }
            }
            return !Set.of("pic", "picture").contains(cfile.getName());
        } else {
            String name = cfile.getName();
            return name.endsWith(".md") || name.endsWith("flyNote") || name.endsWith("txt")
                    || name.endsWith("java") || name.endsWith("xml") || name.endsWith("properties");
        }
    };

    public Tree getTree4ViewArticle(FlyContext flyContext, String noteFileStr, String sceneName) {
        File file = new File(noteFileStr);
        return TreeBuilder.create()
                .root("目录", "")
                .config(treeConfigMap.get(sceneName))
                .filter(TreeBuilder.filePredicate4Article)
                .context(flyContext)
                .articleLoad(articleLoad)
                .buildViewArticle(file);
    }

    private String getBrowserUrl(File file) {
        return TreeUrlUtils.buildBrowserUrl(file);
    }

    public List<TreeNode> getTree4Browser(FlyContext flyContext, List<Path> paths) {
        Tree tree = TreeBuilder.create()
                .root("文件管理", "")
                .config(treeConfigMap.get("browser"))
                .filter(filePredicate4Browser)
                .context(flyContext)
                .build();

        for (Path path : paths) {
            File file = path.toFile();
            TreeNode treeNode = tree.addTreeNodeToRoot(file.getName(), getBrowserUrl(file));
            TreeBuilder.create()
                    .config(treeConfigMap.get("browser"))
                    .filter(filePredicate4Browser)
                    .context(flyContext)
                    .scan(file, treeNode.getId());
        }

        return tree.getTreeNodes();
    }

    public List<TreeNode> getTreeNodes4Articles(FlyContext flyContext) {
        Path path = pathService.getUserDir(flyContext.getPin());

        return TreeBuilder.create()
                .root("目录", "")
                .config(treeConfigMap.get("articles"))
                .filter(treeFilePredicate)
                .context(flyContext)
                .articleLoad(articleLoad)
                .scan(path.toFile())
                .buildNodes();
    }

    public void setPathService(PathService pathService) {
        this.pathService = pathService;
    }

    public void setArticleLoad(ArticleLoad articleLoad) {
        this.articleLoad = articleLoad;
    }

    public void setTreeConfigMap(Map<String, TreeConfig> treeConfigMap) {
        this.treeConfigMap = treeConfigMap;
    }
}
