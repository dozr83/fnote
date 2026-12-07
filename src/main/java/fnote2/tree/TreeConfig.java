package fnote2.tree;

import java.io.File;

/**
 * @author dozr83
 */
public class TreeConfig {
    String target;
    String sceneName;
    boolean addOutLine;
    private boolean addParent;
    private boolean delEmpty;

    public String getTarget() {
        return target;
    }

    public TreeConfig setTarget(String target) {
        this.target = target;
        return this;
    }

    public boolean isAddOutLine() {
        return addOutLine;
    }

    public TreeConfig setAddOutLine(boolean addOutLine) {
        this.addOutLine = addOutLine;
        return this;
    }

    public boolean isAddParent() {
        return addParent;
    }

    public void setAddParent(boolean addParent) {
        this.addParent = addParent;
    }

    public void setDelEmpty(boolean delEmpty) {
        this.delEmpty = delEmpty;
    }

    public boolean isDelEmpty() {
        return delEmpty;
    }

    public String getSceneName() {
        return sceneName;
    }

    public void setSceneName(String sceneName) {
        this.sceneName = sceneName;
    }
}
