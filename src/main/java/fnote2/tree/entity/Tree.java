package fnote2.tree.entity;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author dozr83
 */
public class Tree {
    static final Logger log = LoggerFactory.getLogger(Tree.class);
    private List<TreeNode> treeNodes = new ArrayList<>();
    private AtomicInteger idGen = new AtomicInteger(0);
    private int rootId = -1;

    public Tree() {
    }

    public Tree(String name, String url) {
        this.addRoot(name, url);
    }

    public TreeNode genNextTreeNode(int pid, String name, String url) {
        int id = idGen.getAndIncrement();
        TreeNode treeNode = new TreeNode(id, pid, name, url);
        return treeNode;
    }

    private TreeNode genNextTreeNodeNotTrim(int pid, String name, String url) {
        int id = idGen.getAndIncrement();
        TreeNode treeNode = new TreeNode(id, pid, name, url, false);
        return treeNode;
    }

    public TreeNode addTreeNodeToRoot(String name, String url) {
        return this.addTreeNode(this.getRoot().getId(), name, url);
    }

    public TreeNode addTreeNode(int pid, String name, String url) {
        TreeNode treeNode = genNextTreeNode(pid, name, url);
        treeNodes.add(treeNode);
        return treeNode;
    }

    public TreeNode addTreeNodeNotTrim(int pid, String name, String url) {
        TreeNode treeNode = genNextTreeNodeNotTrim(pid, name, url);
        treeNodes.add(treeNode);
        return treeNode;
    }

    public TreeNode addRoot(String name, String url) {
        if (treeNodes.size() != 0) {
            throw new RuntimeException("already had root");
        }
        int id = idGen.getAndIncrement();
        TreeNode treeNode = new TreeNode(id, rootId, name, url);
        treeNodes.add(treeNode);
        return treeNode;
    }

    public void remove(TreeNode treeNode) {
        treeNodes.remove(treeNode);
    }

    public List<TreeNode> getTreeNodes() {
        return treeNodes;
    }

    public TreeNode getRoot() {
        if (treeNodes.size() == 0) {
            return null;
        }
        return treeNodes.get(0);
    }
}