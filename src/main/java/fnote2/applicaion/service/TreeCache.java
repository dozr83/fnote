package fnote2.applicaion.service;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import fnote2.tree.entity.TreeNode;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author dozr83
 */
public class TreeCache {
    private static Cache<String, List<TreeNode>> treeCache = CacheBuilder
            .newBuilder().maximumSize(100).expireAfterWrite(10, TimeUnit.MINUTES)
            .build();

    public static List<TreeNode> getTreeNodes(String pin) {
        String treeKey = pin + "treeNodes";
        return TreeCache.treeCache.getIfPresent(treeKey);

    }

    public static void putTreeNodes(String pin, List<TreeNode> treeNodes) {
        String treeKey = pin + "treeNodes";
        treeCache.put(treeKey, treeNodes);

    }

    public static void clear(String pin) {
        String treeKey = pin + "treeNodes";
        treeCache.invalidate(treeKey);

    }
}