package fnote2.domain.entity;

import java.nio.file.Path;

/**
 * @author dozr83
 */
public class ArticleFileParam {
    public Path rootPath;

    public Path getRootPath() {
        return rootPath;
    }

    public void setRootPath(Path rootPath) {
        this.rootPath = rootPath;
    }
}
