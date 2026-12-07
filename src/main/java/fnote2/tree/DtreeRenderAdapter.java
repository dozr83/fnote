package fnote2.tree;

import fnote2.tree.entity.TreeNode;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author dozr83
 */
@Component
public class DtreeRenderAdapter implements TreeRenderAdapter {

    @Override
    public String render(List<TreeNode> nodes) {
        StringBuilder sb = new StringBuilder();
        sb.append("var d = new dTree('d');");
        for (TreeNode node : nodes) {
            sb.append(String.format("d.add(%d, %d, '%s', '%s', '%s', '%s', '%s', '%s', %b);",
                    node.getId(), node.getPid(),
                    escapeJsString(node.getName()),
                    escapeJsString(node.getUrl()),
                    escapeJsString(node.getName()),
                    escapeJsString(node.getTarget()),
                    escapeJsString(node.getIcon()),
                    escapeJsString(node.getIconOpen()),
                    node.isOpen()));
        }
        sb.append("document.write(d);");
        return sb.toString();
    }

    private String escapeJsString(String str) {
        if (str == null) {
            return "";
        }
        return str.replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}