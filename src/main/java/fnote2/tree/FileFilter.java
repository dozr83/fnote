package fnote2.tree;

import fnote2.domain.config.FlyContext;

import java.io.File;

/**
 * @author dozr83
 */
public interface FileFilter {
    public boolean test(File file, FlyContext flyContext);
}