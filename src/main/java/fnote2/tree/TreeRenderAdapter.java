package fnote2.tree;

import fnote2.tree.entity.TreeNode;

import java.util.List;

/**
 * @author dozr83
 */
public interface TreeRenderAdapter {
    String render(List<TreeNode> nodes);
}