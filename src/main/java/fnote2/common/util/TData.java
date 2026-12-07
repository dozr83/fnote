package fnote2.common.util;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;

/**
 * Created by dozr83 on 2020/3/15.
 */
public class TData {
    //测试数据目录 userHome/flyDataTest
    public static Path tPath;
    //源文件 userHome/flyDataTest/sourcePath
    public static Path tDataDirPath;

    static {
        if (OsUtil.isWindows()) {
            tPath = Path.of("D:/flyDataTest");
        } else {
            tPath = Path.of(System.getProperty("user.home"), "flyDataTest");
        }
        tDataDirPath = tPath.resolve("资料");
        System.out.println("sourceDirPath:" + tDataDirPath);
    }

    public static void createTestDefaultFiles() throws IOException {
        Files.createDirectories(tDataDirPath.resolve("Java"));
        Files.createDirectories(tDataDirPath.resolve("李白"));
        Files.writeString(tDataDirPath.resolve("readme.md"), "个人资料保存目录");
        Files.writeString(tDataDirPath.resolve("Java/java语法.txt"), "java是面向对象语言");
        Files.writeString(tDataDirPath.resolve("Java/Spring框架.txt"), "Spring框架IOC，AOP，支持MVC");
        Files.writeString(tDataDirPath.resolve("李白/静夜思.txt"), "窗前明月光");
        Files.createDirectories(tDataDirPath.resolve("todo"));
    }

    /**
     * 原生递归删除非空目录（替代 FileUtils.forceDelete）
     */
    private static void deleteDirectory(Path path) throws IOException {
        if (Files.exists(path)) {
            Files.walkFileTree(path, new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    Files.delete(file);
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                    Files.delete(dir);
                    return FileVisitResult.CONTINUE;
                }
            });
        }
    }

    public static void deleteTestDir() throws IOException {
        //删除并重新创建测试目录
        System.out.println("deleteTestDir in:" + tPath);
        deleteDirectory(tPath);
        assert (!Files.exists(tDataDirPath));
    }

    public static void setup() throws Exception {
        //删除测试文件
        deleteTestDir();
        //创建测试文件
        createTestDefaultFiles();
    }

    public static void tearDown() throws Exception {
        deleteDirectory(TData.tPath);
    }
}