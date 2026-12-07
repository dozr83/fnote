package fnote2.domain.infrastructure;

import fnote2.common.PathService;
import fnote2.common.util.PropertisUtil;

import java.nio.file.Path;

/**
 * RootDir:------------/export/myBulldozer
 * ConfigDir:          /export/myBulldozer/config-data
 * xxx'UserDir:-----/export/myBulldozer/xxxUser
 * @author dozr83
 */
public class PathServiceImpl implements PathService {
    /// 路径配置
    private Path rootDirPath;

    @Override
    public Path getRootDir() {
        return rootDirPath;
    }

    @Override
    public Path getUserDir(String pin) {
        return rootDirPath.resolve(pin);
    }

    @Override
    public Path getConfigDir() {
        return rootDirPath.resolve(".bulldozer");
    }


    /**
     * ****** getter and setter below **********
     */


    public void setRootDirPath(String rootDirPath) {
        this.rootDirPath = Path.of(PropertisUtil.adjustPath(rootDirPath));
    }


}
