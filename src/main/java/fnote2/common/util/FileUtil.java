package fnote2.common.util;

import org.apache.commons.codec.binary.Hex;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * 统一封装文件访问
 *
 * @author dozr83
 */
public class FileUtil {
    private static Charset fileCharset = Charset.forName("utf-8");
    /**
     * 特殊文件视作空文件
     */
    public static final Set<String> emptyFiles = new HashSet<>();

    static {
        //DS_Store是Mac OS保存文件夹的自定义属性的隐藏文件，如文件的图标位置或背景色
        emptyFiles.add(".DS_Store");
        // Thumbs.db 是一个用于Microsoft Windows XP或mac os x缓存Windows Explorer的缩略图的文件
        emptyFiles.add("Thumbs.db");
    }

    public static void walkAllFileAndDir(File walkDir, Consumer<File> consumer) {
        File[] files = walkDir.listFiles();
        if (null == files) {
            return;
        }
        for (File cfile : files) {
            if (cfile.isDirectory()) {
                consumer.accept(cfile);
                //递归
                walkAllFileAndDir(cfile, consumer);
            } else {
                consumer.accept(cfile);
            }
        }
    }

    /**
     * 遍历文件，不返回文件列表，节省内存。
     *
     * @param walkDir
     * @param refusePredicate
     * @param consumer        返回是否需要继续执行
     */
    public static void walkAllFile(File walkDir, Predicate<File> refusePredicate, Consumer<File> consumer) {
        File[] files = walkDir.listFiles();
        if (null == files) {
            return;
        }
        for (File cfile : files) {
            if (null != refusePredicate && refusePredicate.test(cfile)) {
                continue;
            }
            if (cfile.isDirectory()) {
                //递归
                walkAllFile(cfile, refusePredicate, consumer);
            } else {
                consumer.accept(cfile);
            }
        }
    }

    public static void walkAllFileIgnoreHidden(File walkDir, Predicate<File> refusePredicate, Consumer<File> consumer) {
        File[] files = walkDir.listFiles();
        if (null == files) {
            return;
        }
        for (File cfile : files) {
            if (null != refusePredicate && refusePredicate.test(cfile)) {
                continue;
            }
            if (cfile.isDirectory()) {
                //递归
                if (!cfile.getName().startsWith(".")) {
                    walkAllFileIgnoreHidden(cfile, refusePredicate, consumer);
                }
            } else {
                if (!cfile.getName().startsWith(".")) {
                    consumer.accept(cfile);
                }
            }
        }
    }


    public static void walkAllDir(File walkDir, Predicate<File> refusePredicate, Consumer<File> consumer) {
        File[] files = walkDir.listFiles();
        if (null == files) {
            return;
        }
        for (File cfile : files) {
            if (null != refusePredicate && refusePredicate.test(cfile)) {
                continue;
            }
            if (cfile.isDirectory()) {
                consumer.accept(cfile);
                //递归
                walkAllDir(cfile, refusePredicate, consumer);
            } else {

            }
        }
    }

    public static void walkAllFileIgnoreMacShadowFile(File walkDir, Predicate<File> refusePredicate, Consumer<File> consumer) {
        walkAllFile(walkDir, refusePredicate, file -> {
            if (!file.getAbsolutePath().contains("._")) {
                consumer.accept(file);
            }
        });
    }

    public static void walkAllDirIgnoreHiddenDir(File walkDir, Consumer<File> consumer) {
        walkAllDir(walkDir, file -> {
            if (file.isDirectory() && file.getName().startsWith(".")) {
                return true;
            }
            return false;
        }, consumer);
    }

    public static void walkFiles(File walkDir, Consumer<File> consumer) throws IOException {
        File[] files = walkDir.listFiles();
        if (null == files) {
            return;
        }
        for (File file : walkDir.listFiles()) {
            consumer.accept(file);
        }
    }

    public static void deleteRepeatFiles(Map<File, File> deleteFileMaps) {
        deleteFileMaps.forEach((deleteFile, repeatFile) -> {
            deleteRepeatFile(deleteFile, repeatFile);
        });
    }

    public static boolean deleteEmptyDirIgnoreSpecial(File file) {
        //删除特殊文件
        for (File f : file.listFiles()) {
            if (f.isFile() && emptyFiles.contains(f.getName())) {
                f.delete();
            }
        }
        if (isEmptyDirIgnoreSpecial(file)) {
            return file.delete();
        } else {
            return false;
        }

    }

    /**
     * @param file
     * @return
     */
    public static boolean isEmptyDirIgnoreSpecial(File file) {
        if (file.exists() && file.isDirectory()) {
            for (File f : file.listFiles()) {
                if (f.getName().contains("._")) {
                    continue;
                }
                if (emptyFiles.contains(f.getName())) {
                    continue;
                }
                return false;
            }
            return true;
        } else {
            return false;
        }
    }

    public static int deleteEmptyDirsIgnoreSpecial(Path checkPath) throws IOException {
        AtomicInteger count = new AtomicInteger();
        Files.walk(checkPath).forEach(path -> {
            File file = path.toFile();
            if (isEmptyDirIgnoreSpecial(file)) {
                deleteEmptyDirIgnoreSpecial(file);
                count.addAndGet(1);
            }
        });
        return count.get();
    }

    public static void deleteRepeatFile(File delFile, File retainFile) {
        if (delFile.getAbsolutePath().equals(retainFile.getAbsolutePath())) {
            return;
        }
        if (delFile.length() == retainFile.length() && getMD5(delFile).equals(getMD5(retainFile))) {
            boolean deleted = delFile.delete();
            if (!deleted) {
                throw new RuntimeException("重复文件删除失败：" + delFile.getAbsolutePath());
            }
        }
    }

    public static boolean isImg(File file) {
        if (file.getName().endsWith(".svg")) {
            return true;
        }
        try {
            BufferedImage image = ImageIO.read(file);
            return image != null;
        } catch (IOException ex) {
            return false;
        }
    }


    /**
     * 获取一个文件的md5值(可处理大文件)
     *
     * @return md5 value
     */
    public static String getMD5(File file) {
        try (FileInputStream fileInputStream = new FileInputStream(file)) {
            MessageDigest MD5 = MessageDigest.getInstance("MD5");
            byte[] buffer = new byte[8192];
            int length;
            while ((length = fileInputStream.read(buffer)) != -1) {
                MD5.update(buffer, 0, length);
            }
            return new String(Hex.encodeHex(MD5.digest()));
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }


    public static void writeFileToResponse(OutputStream servletOutputStream, File file) {

        /***
         * 把文件流写入客户端
         */
        try (InputStream inputStream = new FileInputStream(file)) {
            // 创建输入流，读取文件到内存
            // 创建输出流，输出内存到客户端
//            int readLength;
//            byte[] buf = new byte[4096];
//            while (((readLength = inputStream.read(buf)) != -1)) {
//                servletOutputStream.write(buf, 0, readLength);
//            }
            inputStream.transferTo(servletOutputStream);
//            IOUtils.copy(inputStream, servletOutputStream);
            servletOutputStream.flush();

        } catch (IOException e) {
            throw new RuntimeException("文件输出到客户端异常", e);
        } finally {
            if (null != servletOutputStream) {
                try {
                    servletOutputStream.close();
                } catch (IOException e1) {
//                    LogUtil.error(LogUtil.FILE_EXCEPTION, "servletOutputStream.close exception", e1);
                }
            }
        }
    }


    public static File getClassPathFile(String path) {
        try {
            String fullPath = FileUtil.class.getResource(path).getFile();
            return new File(fullPath);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static List<File> getDirSortFiles(File md5Dir, String endWith) {
        File[] filesArray = md5Dir.listFiles(((dir, name) -> name.endsWith(endWith)));
        if (null == filesArray) {
            return List.of();
        }
        List<File> md5Files = Arrays.asList(filesArray);
        Collections.sort(md5Files, (f1, f2) -> {
            long t1 = f1.lastModified();
            long t2 = f2.lastModified();
            Long c = t2 - t1;
            return c.intValue();
        });
        return md5Files;
    }

    public static File getDirLastModifyFile(File md5Dir, String endWith) {
        List<File> md5Files = getDirSortFiles(md5Dir, endWith);
        if (null == md5Files || md5Files.size() == 0) {
            return null;
        }

        File md5File = md5Files.get(0);
        return md5File;
    }

    public static void deleteMoreBeforeFiles(File beZipSourceDir, int maxCount, String endWith) {
        //删除多余的Md5文件 deleteMore md5
        List<File> md5Files = getDirSortFiles(beZipSourceDir, endWith);
        if (md5Files.size() > maxCount) {
            for (int i = maxCount - 1; i < md5Files.size(); i++) {
                md5Files.get(i).delete();
            }
        }
    }

    public static String getSuffix(File file) {
        int lastDotIndex = file.getName().lastIndexOf(".");
        if (-1 == lastDotIndex) {
            return "";
        } else {
            return file.getName().substring(lastDotIndex + 1);
        }
    }

    public static String getNameWithoutSuffix(File file) {
        int lastDotIndex = file.getName().lastIndexOf(".");
        if (-1 == lastDotIndex) {
            return file.getName();
        } else {
            return file.getName().substring(0, lastDotIndex);
        }
    }

    /**
     * 获取文件相对于基础目录的Unix格式子路径
     * 功能：将完整文件路径，转换为【去掉基础目录】后的相对路径，统一使用 / 分隔
     * 示例1：完整路径 D:\data\test\123.txt，基础目录 D:\data → 返回 test/123.txt
     * 示例2：完整路径 /user/data/readme.md，基础目录 /user/data → 返回 readme.md
     * 示例3：完整路径 D:\demo，基础目录 D:\demo → 返回空字符串
     * 示例4：完整路径 /a/b/c/demo.java，基础目录 /a/b → 返回 c/demo.java
     */
    public static String getSubPathUnix(String filePathStr, String baseDirPathStr) {
        // 统一替换为Unix路径分隔符 /
        filePathStr = filePathStr.replace("\\", "/");
        baseDirPathStr = baseDirPathStr.replace("\\", "/");

        // 去掉路径末尾的 /
        if (filePathStr.endsWith("/")) {
            filePathStr = filePathStr.substring(0, filePathStr.length() - 1);
        }
        if (baseDirPathStr.endsWith("/")) {
            baseDirPathStr = baseDirPathStr.substring(0, baseDirPathStr.length() - 1);
        }

        // 路径完全一致，返回空
        if (filePathStr.equals(baseDirPathStr)) {
            return "";
        }

        // 截取相对子路径
        return filePathStr.replace(baseDirPathStr + "/", "");
    }

    public static String getSubPathUnix2(String filePathStr, String baseDirPathStr) {
        return Path.of(baseDirPathStr).relativize(Path.of(filePathStr)).toString();
    }

    public static String trimStartVirgule(String key) {
        if (key.startsWith("/") || key.startsWith("\\")) {
            key = key.substring(1);
        }
        return key;
    }

    /**
     * 纯Java获取文件扩展名（无任何第三方依赖）
     * 效果和 FilenameUtils.getExtension 完全一致
     *
     * @param fileName 文件名
     * @return 扩展名（小写/原样），无扩展名返回空字符串
     */
    public static String getFileExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }
        // 查找最后一个 . 的位置
        int lastDotIndex = fileName.lastIndexOf('.');
        // 没有. 或者 . 在第一个字符（隐藏文件），返回空
        if (lastDotIndex <= 0) {
            return "";
        }
        // 截取扩展名
        return fileName.substring(lastDotIndex + 1);
    }
}