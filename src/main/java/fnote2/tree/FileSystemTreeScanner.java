package fnote2.tree;

import fnote2.tree.entity.Tree;
import fnote2.tree.entity.TreeNode;
import fnote2.tree.entity.FileTreeComparator;
import fnote2.domain.config.FlyContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;

/**
 * @author dozr83
 */
public class FileSystemTreeScanner {

    static final Logger log = LoggerFactory.getLogger(FileSystemTreeScanner.class);

    public int scanFoldersWithChildren(File file, int parentTreeTd, Tree tree,
                                       BiConsumer<TreeNode, File> folderConsumer,
                                       BiConsumer<TreeNode, File> fileConsumer,
                                       FileFilter filePredicate,
                                       boolean delEmpty,
                                       FlyContext flyContext) {
        AtomicInteger count = new AtomicInteger(0);
        if (!file.exists()) {
            log.error("not exists:" + file.getAbsolutePath());
            return 0;
        }
        if (!file.isDirectory()) {
            return 0;
        }
        if (file.getName().startsWith(".")) {
            return 0;
        }
        if (!filePredicate.test(file, flyContext)) {
            return 0;
        }
        File[] files = file.listFiles();
        if (null == files) {
            return 0;
        }
        //得到子文件
        List<File> fileList = Arrays.asList(files);
        //排序子文件，文件夹靠前，文件名排序;20240707改文件靠前
        Collections.sort(fileList, new FileTreeComparator());
        //遍历子文件
        for (File cfile : fileList) {
            //忽略隐藏文件
            if (cfile.getName().startsWith(".")) {
                continue;
            }
            if (!filePredicate.test(cfile, flyContext)) {
                continue;
            }
            if (cfile.isDirectory()) {
                if (cfile.getName().contains("-hidden")) {
                    continue;
                }
                if (cfile.getName().equals(".git")) {
                    continue;
                }
                String url = "";
                String name = cfile.getName().replaceAll("'", "-");
                count.incrementAndGet();
                TreeNode treeNode = tree.addTreeNode(parentTreeTd, name, "");
                folderConsumer.accept(treeNode, cfile);
                //递归
                if (scanFoldersWithChildren(cfile, treeNode.getId(), tree, folderConsumer, fileConsumer, filePredicate, delEmpty, flyContext) <= 0 && delEmpty) {
                    tree.remove(treeNode);
                }
            } else {
                if (filePredicate.test(cfile, flyContext)) {
                    TreeNode treeNode = addFile2Tree(tree, parentTreeTd, "", cfile);
                    treeNode.setFile(cfile);
                    fileConsumer.accept(treeNode, cfile);
                    count.incrementAndGet();
                }

            }
        }
        return count.get();
    }

    public TreeNode addFile2Tree(Tree tree, int parentTreeTd, String fileUrl, File cfile) {
        String url = fileUrl + URLEncoder.encode(cfile.getAbsolutePath(), StandardCharsets.UTF_8);
        String name = cfile.getName().replaceAll("'", "-");
        return tree.addTreeNode(parentTreeTd, name, url);
    }
}